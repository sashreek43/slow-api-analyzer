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
public class ThroughputRegressionAnalyzer implements PerformanceAnalyzer {

	@Override
	public AnalyzerResult analyze(AnalyzeRequest request, NormalizedEvidence e) {
		boolean highTraffic = e.requestCount() >= 1000;
		boolean elevatedErrors = e.errorRate() >= 0.02;

		if (!highTraffic && !elevatedErrors) return AnalyzerResult.empty();

		double confidence = 0.45 + (highTraffic ? 0.15 : 0.0) + (elevatedErrors ? 0.15 : 0.0);

		var cause = new Cause(
				"traffic_or_error_pressure",
				"High traffic and/or elevated error rate can cause cascading latency (retries, pool exhaustion, GC pressure, queueing).",
				clamp(confidence, 0.0, 0.85),
				List.of(
						new MetricSupport("requestCount", (double) e.requestCount(), "count", "Requests in the observation window"),
						new MetricSupport("errorRate", e.errorRate(), "ratio", "Errors/requests in the observation window")
				)
		);

		var fix = new FixStep(
				"stabilize_under_load",
				"Stabilize the endpoint under load",
				"Reducing retries, adding backpressure, and right-sizing pools typically reduces tail latency during traffic spikes.",
				"medium",
				"medium",
				List.of(
						"Check thread pool saturation and queueing (Tomcat threads, async executors)",
						"Check DB/HTTP connection pool saturation and timeouts",
						"Add rate limiting/backpressure for abusive clients if applicable",
						"Investigate retries that multiply load when dependencies slow down"
				)
		);

		return new AnalyzerResult(List.of(cause), List.of(fix));
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}

