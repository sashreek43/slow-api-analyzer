package com.slowapi.analysis;

import com.slowapi.model.AnalyzeRequest;

public interface PerformanceAnalyzer {
	AnalyzerResult analyze(AnalyzeRequest request, NormalizedEvidence evidence);
}

