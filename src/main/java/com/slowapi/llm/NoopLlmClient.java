package com.slowapi.llm;

import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.AnalyzeResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(prefix = "slowapi.llm", name = "enabled", havingValue = "false", matchIfMissing = true)
public class NoopLlmClient implements LlmClient {
	@Override
	public AnalyzeResponse enhance(AnalyzeRequest request, AnalyzeResponse baseResponse) {
		return baseResponse;
	}
}

