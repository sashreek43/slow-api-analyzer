package com.slowapi.analysis;

import com.slowapi.model.AnalyzeResponse.Cause;
import com.slowapi.model.AnalyzeResponse.FixStep;
import java.util.List;

public record AnalyzerResult(
		List<Cause> causes,
		List<FixStep> fixSteps
) {
	public static AnalyzerResult empty() {
		return new AnalyzerResult(List.of(), List.of());
	}
}

