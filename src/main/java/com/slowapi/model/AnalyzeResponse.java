package com.slowapi.model;

import java.util.List;

public record AnalyzeResponse(
		EndpointRef endpoint,
		List<Cause> whySlow,
		List<FixStep> fixPlan,
		List<PatchSuggestion> patchSuggestions,
		SafetyNotes safety
) {
	public record Cause(
			String id,
			String reason,
			double confidence,
			List<MetricSupport> supportingMetrics
	) {
	}

	public record MetricSupport(
			String metric,
			Double value,
			String unit,
			String note
	) {
	}

	public record FixStep(
			String id,
			String title,
			String rationale,
			String expectedImpact,
			String risk,
			List<String> actions
	) {
	}

	public record PatchSuggestion(
			String id,
			String title,
			String appliesTo,
			String beforeSnippet,
			String afterSnippet,
			String notes
	) {
	}

	public record SafetyNotes(
			boolean requiresReview,
			List<String> notes
	) {
	}
}

