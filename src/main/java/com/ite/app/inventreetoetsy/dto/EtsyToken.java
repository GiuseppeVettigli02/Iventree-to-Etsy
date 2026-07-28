package com.ite.app.inventreetoetsy.dto;

import java.time.Instant;

public record EtsyToken(String accessToken, String refreshToken, Instant expiresAt) {

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt.minusSeconds(60));
    }
}