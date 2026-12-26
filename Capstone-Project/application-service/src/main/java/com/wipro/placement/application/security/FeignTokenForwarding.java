package com.wipro.placement.application.security;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

// Service-to-service security: when this service calls another one through Feign, it passes on
// the caller's JWT, so the other service applies the same user's role.
@Configuration
public class FeignTokenForwarding {

    @Bean
    public RequestInterceptor forwardJwt() {
        return template -> {
            RequestAttributes attrs = RequestContextHolder.getRequestAttributes();
            if (attrs != null) {
                Object token = attrs.getAttribute(JwtAuthFilter.TOKEN_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
                if (token != null) {
                    template.header("Authorization", "Bearer " + token);
                }
            }
        };
    }
}
