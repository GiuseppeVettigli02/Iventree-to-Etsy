package com.ite.app.inventreetoetsy.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record EtsyTokenResponse(

        @JsonProperty("access_token")
        String accessToken,

        @JsonProperty("refresh_token")
        String refreshToken,

        @JsonProperty("expires_in")
        long expiresIn,

        @JsonProperty("token_type")
        String tokenType

){}