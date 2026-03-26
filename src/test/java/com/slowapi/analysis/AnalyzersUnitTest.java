package com.slowapi.analysis;

import com.slowapi.analysis.analyzers.DatabaseLatencyAnalyzer;
import com.slowapi.analysis.analyzers.ExternalCallLatencyAnalyzer;
import com.slowapi.analysis.analyzers.SerializationAnalyzer;
import com.slowapi.model.AnalyzeRequest;
import com.slowapi.model.EndpointEvidence;
import com.slowapi.model.EndpointRef;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class AnalyzersUnitTest {

	@Test
	void dbAnalyzer_emitsCauseAndFixWhenDbDominates() {
		var req = new AnalyzeRequest("svc", new EndpointRef("/x", "GET"),
				new EndpointEvidence(500.0, 350.0, 0.0, 150.0, 0.0, false, 10L, 0.0), null);
		var e = NormalizedEvidence.from(req.evidence());

		var out = new DatabaseLatencyAnalyzer().analyze(req, e);
		assertThat(out.causes()).isNotEmpty();
		assertThat(out.fixSteps()).isNotEmpty();
	}

	@Test
	void externalAnalyzer_emitsCauseAndFixWhenExternalDominates() {
		var req = new AnalyzeRequest("svc", new EndpointRef("/x", "GET"),
				new EndpointEvidence(400.0, 20.0, 300.0, 50.0, 30.0, false, 0L, 0.0), null);
		var e = NormalizedEvidence.from(req.evidence());

		var out = new ExternalCallLatencyAnalyzer().analyze(req, e);
		assertThat(out.causes()).isNotEmpty();
		assertThat(out.fixSteps()).isNotEmpty();
	}

	@Test
	void serializationAnalyzer_emitsCauseAndFixWhenSerializationHigh() {
		var req = new AnalyzeRequest("svc", new EndpointRef("/x", "GET"),
				new EndpointEvidence(200.0, 0.0, 0.0, 50.0, 120.0, false, 0L, 0.0), null);
		var e = NormalizedEvidence.from(req.evidence());

		var out = new SerializationAnalyzer().analyze(req, e);
		assertThat(out.causes()).isNotEmpty();
		assertThat(out.fixSteps()).isNotEmpty();
	}
}

