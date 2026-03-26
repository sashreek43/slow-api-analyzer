package com.slowapi.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record EndpointRef(
		@NotBlank String path,
		@NotBlank @Pattern(regexp = "GET|POST|PUT|PATCH|DELETE|HEAD|OPTIONS|TRACE") String method
) {
}

