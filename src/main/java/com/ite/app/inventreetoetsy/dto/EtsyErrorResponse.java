package com.ite.app.inventreetoetsy.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record EtsyErrorResponse(

        String error,
        @JsonProperty("error_description")
        String errorDescription

) {
}