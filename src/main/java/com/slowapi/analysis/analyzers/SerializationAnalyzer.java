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
public class SerializationAnalyzer implements PerformanceAnalyzer {

	@Override
	public AnalyzerResult analyze(AnalyzeRequest request, NormalizedEvidence e) {
		if (e.totalMs() <= 0 || e.serializationMs() <= 0) return AnalyzerResult.empty();

		double serShare = e.shareOfTotal(e.serializationMs());
		boolean significant = (serShare >= 0.25 && e.serializationMs() >= 25) || e.serializationMs() >= 150;
		if (!significant) return AnalyzerResult.empty();

		double confidence = clamp(0.45 + (serShare * 0.4), 0.0, 0.9);
		var cause = new Cause(
				"serialization_overhead",
				"Serialization/deserialization is taking a meaningful share of request time. This often points to large payloads, overly deep object graphs, or inefficient DTO mapping.",
				confidence,
				List.of(
						new MetricSupport("serializationMs", e.serializationMs(), "ms", "Reported serialization time"),
						new MetricSupport("serializationShare", serShare, "ratio", "serializationMs/totalMs")
				)
		);

		var fix = new FixStep(
				"reduce_payload_and_mapping",
				"Reduce payload size and optimize serialization",
				"Reducing response size and simplifying DTOs typically improves serialization time and network transfer.",
				"medium",
				"low",
				List.of(
						"Return only required fields (trim DTOs, avoid sending entire entities)",
						"Add pagination for large lists",
						"Avoid bidirectional relationships leaking into JSON; use DTOs and @JsonIgnore where appropriate",
						"Consider compression for large responses if clients support it"
				)
		);

		return new AnalyzerResult(List.of(cause), List.of(fix));
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}

