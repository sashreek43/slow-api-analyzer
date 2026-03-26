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
public class BlockingThreadAnalyzer implements PerformanceAnalyzer {

	@Override
	public AnalyzerResult analyze(AnalyzeRequest request, NormalizedEvidence e) {
		if (!e.blockingIndicator()) return AnalyzerResult.empty();

		double confidence = 0.6;
		var cause = new Cause(
				"blocking_calls_detected",
				"Blocking calls were indicated. Blocking I/O on request threads can amplify latency under load and reduce throughput.",
				confidence,
				List.of(
						new MetricSupport("blockingIndicator", 1.0, "bool", "Provided by caller")
				)
		);

		var fix = new FixStep(
				"reduce_blocking_calls",
				"Reduce or isolate blocking operations",
				"Moving blocking I/O off request threads or using non-blocking clients can reduce latency and improve scalability.",
				"medium",
				"medium",
				List.of(
						"Identify the blocking operations for this endpoint (DB calls, file I/O, external HTTP calls)",
						"Ensure connection pools are sized appropriately and not exhausted under load",
						"Consider async execution for long-running tasks (queue/background worker)",
						"If using reactive stack, avoid blocking in event loops; otherwise isolate with dedicated executors"
				)
		);

		return new AnalyzerResult(List.of(cause), List.of(fix));
	}
}

