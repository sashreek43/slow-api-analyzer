package com.slowapi.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AnalyzeRequest(
		@NotBlank String serviceName,
		@NotNull @Valid EndpointRef endpoint,
		@NotNull @Valid EndpointEvidence evidence,
		@Valid AnalyzeContext context
) {
}

