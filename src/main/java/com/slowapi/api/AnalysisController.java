package com.slowapi.api;

import com.slowapi.analysis.EvidenceNormalizer;
import com.slowapi.analysis.RuleEngine;
import com.slowapi.patch.PatchSuggestionComposer;
import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.AnalyzeResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/")
public class AnalysisController {
	private static final Logger log = LoggerFactory.getLogger(AnalysisController.class);

	private final EvidenceNormalizer evidenceNormalizer;
	private final RuleEngine ruleEngine;
	private final PatchSuggestionComposer patchSuggestionComposer;

	public AnalysisController(EvidenceNormalizer evidenceNormalizer, RuleEngine ruleEngine, PatchSuggestionComposer patchSuggestionComposer) {
		this.evidenceNormalizer = evidenceNormalizer;
		this.ruleEngine = ruleEngine;
		this.patchSuggestionComposer = patchSuggestionComposer;
	}

	@PostMapping(path = "/analyze", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
	public AnalyzeResponse analyze(@Valid @RequestBody AnalyzeRequest request) {
		long startNs = System.nanoTime();
		var normalized = evidenceNormalizer.normalize(request.evidence());
		var result = ruleEngine.analyze(request, normalized);
		var patchSuggestions = patchSuggestionComposer.compose(request.context());

		var safety = new AnalyzeResponse.SafetyNotes(true, List.of(
				"Generated suggestions require engineering review.",
				"Tool does not ingest full source code; patch suggestions are best-effort templates."
		));

		var response = new AnalyzeResponse(request.endpoint(), result.causes(), result.fixPlan(), patchSuggestions, safety);
		long elapsedMs = (System.nanoTime() - startNs) / 1_000_000;
		log.info("analyze endpoint={} method={} totalMs={} causes={} fixSteps={} patches={} elapsedMs={}",
				request.endpoint().path(),
				request.endpoint().method(),
				normalized.totalMs(),
				response.whySlow().size(),
				response.fixPlan().size(),
				response.patchSuggestions().size(),
				elapsedMs
		);
		return response;
	}
}

