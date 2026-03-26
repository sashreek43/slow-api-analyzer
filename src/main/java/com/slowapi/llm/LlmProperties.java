package com.slowapi.llm;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "slowapi.llm")
public record LlmProperties(
		boolean enabled,
		String provider,
		String endpoint,
		String apiKey
) {
}

