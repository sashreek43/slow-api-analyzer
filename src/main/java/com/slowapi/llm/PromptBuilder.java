package com.slowapi.llm;

import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.AnalyzeResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class PromptBuilder {
	private final ObjectMapper om;

	public PromptBuilder(ObjectMapper om) {
		this.om = om;
	}

	public String build(AnalyzeRequest request, AnalyzeResponse baseResponse) {
		try {
			return """
					You are an API performance expert. Improve the following analysis.
					Return ONLY valid JSON that matches the provided JSON schema shape.
					Do not include markdown fences.

					INPUT_REQUEST_JSON:
					%s

					BASE_RESPONSE_JSON:
					%s
					"""
					.formatted(om.writeValueAsString(request), om.writeValueAsString(baseResponse));
		} catch (JsonProcessingException e) {
			throw new IllegalStateException("Failed to serialize prompt inputs", e);
		}
	}
}

