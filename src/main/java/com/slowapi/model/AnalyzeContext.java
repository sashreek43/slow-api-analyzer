package com.slowapi.model;

import java.util.List;

public record AnalyzeContext(
		List<CodeSnippet> codeSnippets,
		List<String> sqlQueries,
		List<String> externalCallDescriptions
) {
	public record CodeSnippet(
			String title,
			String language,
			String code
	) {
	}
}

