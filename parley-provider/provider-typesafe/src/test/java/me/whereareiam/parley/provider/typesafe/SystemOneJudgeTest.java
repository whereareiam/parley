package me.whereareiam.parley.provider.typesafe;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SystemOneJudgeTest {
	private static final String KEY = "ts-test-key";
	private static final ObjectMapper JSON = new ObjectMapper();

	private final List<Received> received = new ArrayList<>();
	private HttpServer server;
	private int port;
	private int status;
	private String answer;

	@BeforeEach
	void setUp() throws IOException {
		server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		server.createContext("/v1/systemone", exchange -> {
			String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
			received.add(new Received(exchange.getRequestMethod(), exchange.getRequestHeaders().getFirst("Authorization"), body));
			byte[] bytes = answer.getBytes(StandardCharsets.UTF_8);
			exchange.sendResponseHeaders(status, bytes.length);
			try (OutputStream out = exchange.getResponseBody()) {
				out.write(bytes);
			}
		});
		server.start();
		port = server.getAddress().getPort();
	}

	@AfterEach
	void tearDown() {
		server.stop(0);
	}

	@Test
	void aQuestion_IsPostedWithTheStateAndKeyAndItsProbabilityRead() throws IOException {
		answer(200, "{\"answers\": {\"meant\": {\"noul\": 0.83}}, \"usage\": {\"input_tokens\": 120, \"output_tokens\": 1}}");

		Estimate estimate = judge().estimate("Ann: hey yui\nBob: what do you think?", "Is it meant for Yui?");

		assertEquals(0.83, estimate.getProbability());
		assertEquals(Usage.builder().input(120).output(1).build(), estimate.getUsage());
		Received request = received.getFirst();
		JsonNode body = JSON.readTree(request.body());
		assertEquals("POST", request.method());
		assertEquals("Bearer " + KEY, request.authorization());
		assertEquals("jev-latest", body.get("model").asText());
		assertEquals("Ann: hey yui\nBob: what do you think?", body.get("state").asText());
		assertEquals("noul", body.at("/questions/meant/type").asText());
		assertEquals("Is it meant for Yui?", body.at("/questions/meant/instructions").asText());
	}

	@Test
	void aRefusedRequest_FailsWithTheProvidersDetailAndWithoutTheKey() {
		answer(400, "{\"detail\": \"state is empty\"}");

		JudgeFailedException failure = assertThrows(JudgeFailedException.class, () -> judge().estimate("", "Is it meant for Yui?"));

		assertEquals("typesafe/jev-latest", failure.getJudge());
		assertTrue(failure.getMessage().contains("400: state is empty"), failure.getMessage());
		assertFalse(failure.getMessage().contains(KEY), failure.getMessage());
	}

	@Test
	void invalidRequests_FailWithTheirValidationErrors() {
		answer(422, "[{\"loc\": [\"body\", \"questions\"], \"msg\": \"field required\"}]");

		JudgeFailedException failure = assertThrows(JudgeFailedException.class, () -> judge().estimate("Ann: hi", "?"));

		assertTrue(failure.getDetail().contains("422: field required"), failure.getDetail());
	}

	@Test
	void anAnswerWithoutAProbability_Fails() {
		answer(200, "{\"answers\": {}}");

		assertThrows(JudgeFailedException.class, () -> judge().estimate("Ann: hi", "Is it meant for Yui?"));
	}

	@Test
	void aProviderThatDoesNotAnswer_Fails() {
		server.stop(0);

		JudgeFailedException failure = assertThrows(JudgeFailedException.class, () -> judge().estimate("Ann: hi", "?"));

		assertTrue(failure.getDetail().startsWith("TypeSafe did not answer"), failure.getDetail());
	}

	private void answer(int status, String body) {
		this.status = status;
		this.answer = body;
	}

	private Judge judge() {
		ProviderSettings provider = ProviderSettings.builder()
				.name("typesafe")
				.protocol("typesafe")
				.url("http://127.0.0.1:" + port + "/v1/")
				.key(KEY)
				.timeout(Duration.ofSeconds(5))
				.build();

		return new TypeSafeProtocol().judge(provider, "jev-latest");
	}

	private record Received(String method, String authorization, String body) {
	}
}
