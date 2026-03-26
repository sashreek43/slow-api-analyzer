package com.slowapi.llm;

import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.AnalyzeResponse;

public interface LlmClient {
	AnalyzeResponse enhance(AnalyzeRequest request, AnalyzeResponse baseResponse);
}

