package com.slowapi.analysis.analyzers;

import com.slowapi.analysis.AnalyzerResult;
import com.slowapi.analysis.NormalizedEvidence;
import com.slowapi.analysis.PerformanceAnalyzer;
import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.AnalyzeResponse.Cause;
import com.slowapi.model.AnalyzeResponse.FixStep;
import com.slowapi.model.AnalyzeResponse.MetricSupport;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ExternalCallLatencyAnalyzer implements PerformanceAnalyzer {

	@Override
	public AnalyzerResult analyze(AnalyzeRequest request, NormalizedEvidence e) {
		if (e.totalMs() <= 0 || e.externalMs() <= 0) return AnalyzerResult.empty();

		double extShare = e.shareOfTotal(e.externalMs());
		boolean dominant = extShare >= 0.5 && e.externalMs() >= 50;
		boolean significant = extShare >= 0.3 && e.externalMs() >= 100;
		if (!dominant && !significant) return AnalyzerResult.empty();

		double confidence = clamp(0.55 + (extShare * 0.35), 0.0, 0.95);
		var cause = new Cause(
				"external_latency_dominant",
				"External API calls are a large share of total latency. This often indicates slow dependencies, missing timeouts/retries, no caching, or sequential calls that could be parallelized.",
				confidence,
				List.of(
						new MetricSupport("externalMs", e.externalMs(), "ms", "Reported external-call time"),
						new MetricSupport("externalShare", extShare, "ratio", "externalMs/totalMs")
				)
		);

		var fix = new FixStep(
				"optimize_external_calls",
				"Reduce external-call latency and tail risks",
				"External calls often improve by adding timeouts, limiting retries, caching results, and parallelizing independent calls.",
				"high",
				"medium",
				List.of(
						"Ensure connect/read timeouts are set for outbound HTTP clients",
						"Add circuit breaker and bounded retries for transient failures",
						"Cache stable dependency responses (per user/tenant if needed)",
						"Parallelize independent external calls where safe",
						"Consider moving long work to async/background if user can accept eventual consistency"
				)
		);

		return new AnalyzerResult(List.of(cause), List.of(fix));
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}

