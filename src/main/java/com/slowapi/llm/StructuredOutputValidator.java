package com.slowapi.llm;

import com.slowapi.model.AnalyzeResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

@Component
public class StructuredOutputValidator {
	private final ObjectMapper om;

	public StructuredOutputValidator(ObjectMapper om) {
		this.om = om;
	}

	public AnalyzeResponse parseResponseJson(String json) {
		try {
			return om.readValue(json, AnalyzeResponse.class);
		} catch (JsonProcessingException e) {
			throw new IllegalArgumentException("LLM output was not valid AnalyzeResponse JSON", e);
		}
	}
}

