package com.slowapi.analysis;

import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.AnalyzeResponse.Cause;
import com.slowapi.model.AnalyzeResponse.FixStep;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RuleEngine {
	private final List<PerformanceAnalyzer> analyzers;

	public RuleEngine(List<PerformanceAnalyzer> analyzers) {
		this.analyzers = analyzers;
	}

	public RuleEngineResult analyze(AnalyzeRequest request, NormalizedEvidence evidence) {
		List<Cause> causes = new ArrayList<>();
		List<FixStep> fixSteps = new ArrayList<>();

		for (var analyzer : analyzers) {
			var r = analyzer.analyze(request, evidence);
			if (r == null) continue;
			causes.addAll(r.causes());
			fixSteps.addAll(r.fixSteps());
		}

		causes.sort(Comparator.comparingDouble(RuleEngine::causeScore).reversed());
		fixSteps.sort(Comparator.comparing(RuleEngine::impactRank).reversed());
		return new RuleEngineResult(List.copyOf(causes), List.copyOf(fixSteps));
	}

	private static double causeScore(Cause c) {
		if (c == null) return 0.0;
		return c.confidence();
	}

	private static int impactRank(FixStep step) {
		if (step == null || step.expectedImpact() == null) return 0;
		return switch (step.expectedImpact().toLowerCase()) {
			case "high" -> 3;
			case "medium" -> 2;
			case "low" -> 1;
			default -> 0;
		};
	}

	public record RuleEngineResult(List<Cause> causes, List<FixStep> fixPlan) {}
}

