package com.slowapi.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class AnalysisControllerContractTest {

	@Autowired MockMvc mvc;
	@Autowired ObjectMapper om;

	@Test
	void analyze_returnsExpectedTopLevelShape() throws Exception {
		String req = """
				{
				  "serviceName": "orders",
				  "endpoint": { "path": "/api/orders", "method": "GET" },
				  "evidence": {
				    "totalMs": 520,
				    "dbMs": 360,
				    "externalMs": 80,
				    "internalMs": 60,
				    "serializationMs": 20,
				    "blockingIndicator": true,
				    "requestCount": 4200,
				    "errorRate": 0.03
				  }
				}
				""";

		String body = mvc.perform(
						post("/analyze")
								.contentType(MediaType.APPLICATION_JSON)
								.content(req)
				)
				.andExpect(status().isOk())
				.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
				.andReturn()
				.getResponse()
				.getContentAsString();

		JsonNode json = om.readTree(body);
		assertThat(json.get("endpoint")).isNotNull();
		assertThat(json.get("whySlow")).isNotNull();
		assertThat(json.get("fixPlan")).isNotNull();
		assertThat(json.get("patchSuggestions")).isNotNull();
		assertThat(json.get("safety")).isNotNull();
		assertThat(json.get("safety").get("requiresReview").asBoolean()).isTrue();

		assertThat(json.get("whySlow").isArray()).isTrue();
		assertThat(json.get("whySlow").size()).isGreaterThan(0);
		assertThat(json.get("fixPlan").isArray()).isTrue();
		assertThat(json.get("fixPlan").size()).isGreaterThan(0);
	}

	@Test
	void analyze_rejectsInvalidMethod() throws Exception {
		String req = """
				{
				  "serviceName": "orders",
				  "endpoint": { "path": "/api/orders", "method": "FETCH" },
				  "evidence": { "totalMs": 10 }
				}
				""";

		mvc.perform(
						post("/analyze")
								.contentType(MediaType.APPLICATION_JSON)
								.content(req)
				)
				.andExpect(status().isBadRequest());
	}

	@Test
	void analyze_includesPatchSuggestionsWhenContextProvided() throws Exception {
		String req = """
				{
				  "serviceName": "orders",
				  "endpoint": { "path": "/api/orders", "method": "GET" },
				  "evidence": {
				    "totalMs": 520,
				    "dbMs": 360,
				    "externalMs": 80,
				    "internalMs": 60,
				    "serializationMs": 20
				  },
				  "context": {
				    "sqlQueries": ["select * from orders where user_id = ?"],
				    "externalCallDescriptions": ["GET https://inventory/api/v1/check"],
				    "codeSnippets": [
				      { "title": "controller", "language": "java", "code": "return service.getOrders();" }
				    ]
				  }
				}
				""";

		String body = mvc.perform(
						post("/analyze")
								.contentType(MediaType.APPLICATION_JSON)
								.content(req)
				)
				.andExpect(status().isOk())
				.andReturn()
				.getResponse()
				.getContentAsString();

		JsonNode json = om.readTree(body);
		assertThat(json.get("patchSuggestions").isArray()).isTrue();
		assertThat(json.get("patchSuggestions").size()).isGreaterThan(0);
	}
}

