package com.slowapi.analysis;

import com.slowapi.model.EndpointEvidence;
import org.springframework.stereotype.Component;

@Component
public class EvidenceNormalizer {
	public NormalizedEvidence normalize(EndpointEvidence raw) {
		return NormalizedEvidence.from(raw);
	}
}

