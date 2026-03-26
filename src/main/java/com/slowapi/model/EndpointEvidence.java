package com.slowapi.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record EndpointEvidence(
		@NotNull @DecimalMin("0") Double totalMs,
		@DecimalMin("0") Double dbMs,
		@DecimalMin("0") Double externalMs,
		@DecimalMin("0") Double internalMs,
		@DecimalMin("0") Double serializationMs,
		Boolean blockingIndicator,
		@Min(0) Long requestCount,
		@DecimalMin("0.0") @DecimalMax("1.0") Double errorRate
) {
}

