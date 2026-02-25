package com.raven.challenge.calculator.dto.client;

import com.fasterxml.jackson.annotation.JsonProperty;

public record MailboxLayerResponse(
        String email,
        @JsonProperty("format_valid") boolean formatValid,
        @JsonProperty("mx_found") boolean mxFound,
        @JsonProperty("disposable") boolean disposable,
        double score
) {}
