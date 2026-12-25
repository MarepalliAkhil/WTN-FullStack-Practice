package com.wipro.placement.student.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Spring Security: stateless JWT login + role-based authorization.
// Student Service rules:
//   POST /auth/login, /auth/token, /auth/register, /auth/logout ... everyone
//   PUT /auth/password ............................................ every logged-in user
//   /students/me (GET, PUT), /students/me/resumes/**, /students/me/eligible-drives, /notifications/** ... STUDENT
//   GET /students, PUT /students/{id}/verification ............... ADMIN, FACULTY (faculty / recruiter)
//   GET /students/{id}/resumes/{resumeId}/file ..................... ADMIN, FACULTY
//   GET /students/{id} ............................................ ADMIN, FACULTY, or that STUDENT
//   DELETE /students/{id}, /users/**, /mail/**, /actuator/** ...... ADMIN
// CSRF protection is switched off because the API is stateless and the cookie is SameSite=Strict
// (a browser never sends it with a request started from another site).
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtService jwtService) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e.authenticationEntryPoint(SecurityErrors.unauthorized())
                        .accessDeniedHandler(SecurityErrors.forbidden()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs/**",
                                "/actuator/health/**", "/error").permitAll()

                        // public: login, self-registration, logout
                        .requestMatchers(HttpMethod.POST, "/auth/login", "/auth/token", "/auth/register",
                                "/auth/logout").permitAll()
                        // user accounts and monitoring: ADMIN only
                        .requestMatchers("/users/**", "/mail/**", "/actuator/**").hasRole("ADMIN")
                        // the student's own profile, eligible drives and notifications
                        .requestMatchers("/students/me", "/students/me/**", "/notifications/**").hasRole("STUDENT")
                        // verifying a profile: placement coordinator or placement officer
                        .requestMatchers(HttpMethod.PUT, "/students/{id}/verification").hasAnyRole("ADMIN", "FACULTY")
                        // counts for the staff dashboard
                        .requestMatchers(HttpMethod.GET, "/students/stats").hasAnyRole("ADMIN", "FACULTY")
                        // one student: staff, or that student (checked again in the controller)
                        .requestMatchers(HttpMethod.GET, "/students/{id}").authenticated()
                        // the student list: ADMIN and FACULTY
                        .requestMatchers(HttpMethod.GET, "/students/**").hasAnyRole("ADMIN", "FACULTY")
                        // deleting a student: ADMIN only
                        .requestMatchers(HttpMethod.DELETE, "/students/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
