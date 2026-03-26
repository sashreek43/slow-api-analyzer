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
public class DatabaseLatencyAnalyzer implements PerformanceAnalyzer {

	@Override
	public AnalyzerResult analyze(AnalyzeRequest request, NormalizedEvidence e) {
		if (e.totalMs() <= 0 || e.dbMs() <= 0) return AnalyzerResult.empty();

		double dbShare = e.shareOfTotal(e.dbMs());
		boolean dominant = dbShare >= 0.5 && e.dbMs() >= 50;
		boolean significant = dbShare >= 0.3 && e.dbMs() >= 100;

		if (!dominant && !significant) return AnalyzerResult.empty();

		double confidence = clamp(0.55 + (dbShare * 0.35), 0.0, 0.95);

		var cause = new Cause(
				"db_latency_dominant",
				"Database time is a large share of total latency. This often indicates missing indexes, N+1 queries, inefficient joins, or unbounded result sets.",
				confidence,
				List.of(
						new MetricSupport("dbMs", e.dbMs(), "ms", "Reported DB time"),
						new MetricSupport("dbShare", dbShare, "ratio", "dbMs/totalMs")
				)
		);

		var fix = new FixStep(
				"optimize_db_queries",
				"Optimize database queries and indexes",
				"High DB share usually improves by indexing, reducing rows scanned, fixing N+1 patterns, and limiting payload size.",
				"high",
				"medium",
				List.of(
						"Capture slow query logs / APM query samples for this endpoint",
						"Add/adjust indexes for the highest-latency queries",
						"Check for N+1 (multiple similar queries per request) and batch/fetch-join where appropriate",
						"Add pagination and avoid SELECT * for large tables"
				)
		);

		return new AnalyzerResult(List.of(cause), List.of(fix));
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}

