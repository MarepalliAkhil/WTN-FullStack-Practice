package com.wipro.placement.student.dto;

// Only for API tools (Postman, Swagger): the React app never receives the token in a response body
public record TokenResponse(String token, String tokenType, long expiresInSeconds, MeResponse user) {
}
