package com.slowapi.patch;

import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PatchTemplateCatalog {

	public List<PatchTemplate> templates() {
		return List.of(
				PatchTemplate.dbIndexSuggestion(),
				PatchTemplate.outboundHttpTimeouts(),
				PatchTemplate.jdbcBatchingHint(),
				PatchTemplate.paginationHint()
		);
	}

	public record PatchTemplate(
			String id,
			String title,
			String appliesTo,
			String beforeSnippetTemplate,
			String afterSnippetTemplate,
			String notes
	) {
		static PatchTemplate dbIndexSuggestion() {
			return new PatchTemplate(
					"tpl_db_index",
					"Add index for slow WHERE/JOIN columns",
					"database",
					"-- before: (no index)\n-- Identify columns used in WHERE/JOIN\n",
					"-- after: example index\nCREATE INDEX idx_<table>_<col> ON <table>(<col>);\n",
					"Use EXPLAIN/ANALYZE to confirm. Choose composite index order based on query predicates."
			);
		}

		static PatchTemplate outboundHttpTimeouts() {
			return new PatchTemplate(
					"tpl_http_timeouts",
					"Configure outbound HTTP timeouts",
					"external_calls",
					"""
					// before: RestTemplate/WebClient without explicit timeouts
					""",
					"""
					// after: ensure connect/read/response timeouts are set
					// (exact code depends on client; apply to your configured bean)
					""",
					"Timeout configuration is client-specific. Add sensible defaults and avoid unbounded retries."
			);
		}

		static PatchTemplate jdbcBatchingHint() {
			return new PatchTemplate(
					"tpl_jdbc_batching",
					"Enable JDBC batching (when applicable)",
					"database",
					"# before: default batching settings\n",
					"""
					# after: example Hibernate batching (if using Hibernate/JPA)
					spring.jpa.properties.hibernate.jdbc.batch_size=50
					spring.jpa.properties.hibernate.order_inserts=true
					spring.jpa.properties.hibernate.order_updates=true
					""",
					"Only helpful for batch inserts/updates; verify with metrics and DB logs."
			);
		}

		static PatchTemplate paginationHint() {
			return new PatchTemplate(
					"tpl_pagination",
					"Add pagination for large list responses",
					"serialization",
					"""
					// before: endpoint returns full list
					@GetMapping("/items")
					public List<ItemDto> list() { ... }
					""",
					"""
					// after: add pagination
					@GetMapping("/items")
					public Page<ItemDto> list(@RequestParam(defaultValue = "0") int page,
					                         @RequestParam(defaultValue = "20") int size) { ... }
					""",
					"Use stable sorting; ensure clients can page through results."
			);
		}
	}
}

