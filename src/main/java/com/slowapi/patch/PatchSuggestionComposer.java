package com.slowapi.patch;

import com.slowapi.model.AnalyzeContext;

import java.util.ArrayList;
import java.util.List;

import com.slowapi.model.AnalyzeResponse;
import org.springframework.stereotype.Component;

@Component
public class PatchSuggestionComposer {
	private final PatchTemplateCatalog catalog;

	public PatchSuggestionComposer(PatchTemplateCatalog catalog) {
		this.catalog = catalog;
	}

	public List<AnalyzeResponse.PatchSuggestion> compose(AnalyzeContext context) {
		if (context == null) return List.of();

		boolean hasSql = context.sqlQueries() != null && !context.sqlQueries().isEmpty();
		boolean hasSnippets = context.codeSnippets() != null && !context.codeSnippets().isEmpty();
		boolean hasExternal = context.externalCallDescriptions() != null && !context.externalCallDescriptions().isEmpty();

		if (!hasSql && !hasSnippets && !hasExternal) return List.of();

		List<AnalyzeResponse.PatchSuggestion> out = new ArrayList<>();
		for (var tpl : catalog.templates()) {
			boolean relevant = switch (tpl.appliesTo()) {
				case "database" -> hasSql;
				case "external_calls" -> hasExternal || hasSnippets;
				case "serialization" -> hasSnippets;
				default -> false;
			};
			if (!relevant) continue;

			out.add(new AnalyzeResponse.PatchSuggestion(
					tpl.id(),
					tpl.title(),
					tpl.appliesTo(),
					tpl.beforeSnippetTemplate(),
					tpl.afterSnippetTemplate(),
					tpl.notes()
			));
		}
		return List.copyOf(out);
	}
}

