package com.koda.kodadesk.auth.dtos;

public record TokenResponse(
        String accessToken,
        String tokenType,
        long expiresIn) {
    @Override
    public String toString() {
        return "TokenResponse[REDACTED]";
    }

}
