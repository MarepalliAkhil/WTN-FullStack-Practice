package com.wipro.placement.application.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

// Spring Security: stateless JWT login + role-based authorization.
// Application Service rules:
//   POST /applications, GET /applications/me/**, PUT /applications/{id}/withdraw|offer ... STUDENT
//   PUT /applications/{id}/advance|reject, POST /applications/bulk, GET /applications(/export) ... ADMIN, FACULTY
//   GET /applications/{id}(/history) .................................................. staff, or the student who applied
//   /placement-records/**, /reports/** ............................................. ADMIN, FACULTY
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

                        .requestMatchers("/actuator/**").hasRole("ADMIN")
                        // students: apply, my applications, feed, eligibility, withdraw, answer an offer
                        .requestMatchers(HttpMethod.POST, "/assistant/chat").hasRole("STUDENT")
                        // the skill list is public (no personal data): the registration form suggests skills too
                        .requestMatchers(HttpMethod.GET, "/assistant/skills").permitAll()
                        .requestMatchers(HttpMethod.GET, "/assistant/status").authenticated()
                        .requestMatchers(HttpMethod.POST, "/applications").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.GET, "/applications/me", "/applications/me/**").hasRole("STUDENT")
                        .requestMatchers(HttpMethod.PUT, "/applications/{id}/withdraw", "/applications/{id}/offer")
                        .hasRole("STUDENT")
                        // faculty / recruiter and admin: one-click moves, bulk moves, CSV export
                        .requestMatchers(HttpMethod.PUT, "/applications/{id}/advance", "/applications/{id}/reject")
                        .hasAnyRole("ADMIN", "FACULTY")
                        .requestMatchers(HttpMethod.POST, "/applications/bulk").hasAnyRole("ADMIN", "FACULTY")
                        .requestMatchers(HttpMethod.GET, "/applications/export").hasAnyRole("ADMIN", "FACULTY")
                        // one application and its history: staff, or the student who applied (checked again in the service)
                        .requestMatchers(HttpMethod.GET, "/applications/{id}", "/applications/{id}/history").authenticated()
                        // lists, placement records and reports: staff only
                        .requestMatchers("/applications/**", "/placement-records/**", "/reports/**")
                        .hasAnyRole("ADMIN", "FACULTY")
                        .anyRequest().authenticated())
                .addFilterBefore(new JwtAuthFilter(jwtService), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
