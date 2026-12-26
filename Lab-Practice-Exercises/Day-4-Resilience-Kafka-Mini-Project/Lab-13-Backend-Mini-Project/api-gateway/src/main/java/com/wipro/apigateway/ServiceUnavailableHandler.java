package com.wipro.apigateway;

import org.springframework.boot.web.reactive.error.ErrorWebExceptionHandler;
import org.springframework.cloud.gateway.support.NotFoundException;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.ConnectException;
import java.nio.charset.StandardCharsets;

// When the service behind a route is not running, answer 503 Service Unavailable with a clear message
// (instead of a generic 500 error). Other errors are left to Spring Boot's normal handler.
@Component
@Order(-2)
public class ServiceUnavailableHandler implements ErrorWebExceptionHandler {

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, Throwable ex) {
        if (!isServiceDown(ex)) {
            return Mono.error(ex);
        }
        String path = exchange.getRequest().getPath().value();
        String json = "{\"status\":503,\"error\":\"Service Unavailable\","
                + "\"message\":\"The service for " + path + " is not running. Please try again later.\","
                + "\"path\":\"" + path + "\"}";
        exchange.getResponse().setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
        exchange.getResponse().getHeaders().setContentType(MediaType.APPLICATION_JSON);
        DataBuffer buffer = exchange.getResponse().bufferFactory().wrap(json.getBytes(StandardCharsets.UTF_8));
        return exchange.getResponse().writeWith(Mono.just(buffer));
    }

    // ConnectException: the instance is gone but still listed; NotFoundException: no instance in Eureka
    private boolean isServiceDown(Throwable ex) {
        for (Throwable t = ex; t != null; t = t.getCause()) {
            if (t instanceof ConnectException || t instanceof NotFoundException) {
                return true;
            }
        }
        return false;
    }
}
