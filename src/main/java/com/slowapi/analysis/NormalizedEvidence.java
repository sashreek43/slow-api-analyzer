package com.slowapi.analysis;

import com.slowapi.model.EndpointEvidence;
import java.util.Objects;

public record NormalizedEvidence(
		double totalMs,
		double dbMs,
		double externalMs,
		double internalMs,
		double serializationMs,
		boolean blockingIndicator,
		long requestCount,
		double errorRate
) {
	public static NormalizedEvidence from(EndpointEvidence raw) {
		Objects.requireNonNull(raw, "raw evidence");

		double total = nz(raw.totalMs());
		double db = nz(raw.dbMs());
		double external = nz(raw.externalMs());
		double internal = nz(raw.internalMs());
		double serialization = nz(raw.serializationMs());
		boolean blocking = raw.blockingIndicator() != null && raw.blockingIndicator();
		long reqCount = raw.requestCount() == null ? 0L : Math.max(0L, raw.requestCount());
		double err = raw.errorRate() == null ? 0.0 : clamp(raw.errorRate(), 0.0, 1.0);

		double sumParts = db + external + internal + serialization;
		if (total <= 0 && sumParts > 0) {
			total = sumParts;
		} else if (total > 0 && sumParts > total) {
			// Keep total as caller-provided "wall time"; analyzers can use part/total ratios,
			// and we avoid inflating totals due to overlapping measurements in APM data.
		}

		return new NormalizedEvidence(total, db, external, internal, serialization, blocking, reqCount, err);
	}

	public double shareOfTotal(double partMs) {
		if (totalMs <= 0) return 0.0;
		return clamp(partMs / totalMs, 0.0, 1.0);
	}

	private static double nz(Double v) {
		if (v == null) return 0.0;
		return Math.max(0.0, v);
	}

	private static double clamp(double v, double min, double max) {
		return Math.max(min, Math.min(max, v));
	}
}

