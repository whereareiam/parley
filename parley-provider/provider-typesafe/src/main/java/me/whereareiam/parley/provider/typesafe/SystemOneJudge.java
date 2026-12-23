package me.whereareiam.parley.provider.typesafe;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * One System One model of a TypeSafe provider as a judge: it posts the scene as the chat's state and one question of the type
 * {@code noul}, a probability, to {@code /systemone}, and reads the answer and the tokens it took. It retries nothing.
 */
final class SystemOneJudge implements Judge {
	/**
	 * The question's key in the request and the answer.
	 */
	static final String QUESTION = "meant";

	private static final ObjectMapper JSON = new ObjectMapper();

	private final @NotNull String name;
	private final @NotNull String model;
	private final @NotNull String key;
	private final @NotNull URI endpoint;
	private final @NotNull Duration timeout;
	private final @NotNull HttpClient client;

	/**
	 * Creates the judge.
	 *
	 * @param provider the provider's settings: its key and timeout
	 * @param model    the model's id, such as {@code jev-latest}
	 * @param endpoint the address of {@code /systemone}
	 */
	SystemOneJudge(@NotNull ProviderSettings provider, @NotNull String model, @NotNull URI endpoint) {
		this.name = provider.getName() + "/" + model;
		this.model = model;
		this.key = provider.getKey();
		this.endpoint = endpoint;
		this.timeout = provider.getTimeout();
		this.client = HttpClient.newBuilder().connectTimeout(timeout).build();
	}

	@Override
	public @NotNull Estimate estimate(@NotNull String scene, @NotNull String question) {
		HttpRequest request = HttpRequest.newBuilder(endpoint)
				.timeout(timeout)
				.header("Authorization", "Bearer " + key)
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(body(scene, question), StandardCharsets.UTF_8))
				.build();

		HttpResponse<String> response = send(request);
		int status = response.statusCode();
		if (status / 100 != 2)
			throw new JudgeFailedException(name, "TypeSafe answered " + status + ": " + SystemOneErrors.detail(response.body()));

		return estimate(read(response.body()));
	}

	// TypeSafe calls the scene the state.
	private String body(String scene, String question) {
		ObjectNode body = JSON.createObjectNode().put("model", model).put("state", scene);
		body.putObject("questions").putObject(QUESTION).put("type", "noul").put("instructions", question);

		return body.toString();
	}

	private HttpResponse<String> send(HttpRequest request) {
		try {
			return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
		} catch (IOException exception) {
			throw new JudgeFailedException(name, "TypeSafe did not answer: " + exception);
		} catch (InterruptedException exception) {
			Thread.currentThread().interrupt();
			throw new JudgeFailedException(name, "the request was interrupted");
		}
	}

	private JsonNode read(String body) {
		try {
			return JSON.readTree(body);
		} catch (JsonProcessingException exception) {
			throw new JudgeFailedException(name, "TypeSafe's answer is not JSON: " + exception.getOriginalMessage());
		}
	}

	private Estimate estimate(JsonNode answer) {
		JsonNode probability = answer.path("answers").path(QUESTION).path("noul");
		if (!probability.isNumber()) throw new JudgeFailedException(name, "TypeSafe's answer holds no probability: " + answer);

		JsonNode tokens = answer.path("usage");
		Usage usage = Usage.builder().input(tokens.path("input_tokens").asInt()).output(tokens.path("output_tokens").asInt()).build();

		return new Estimate(probability.asDouble(), usage);
	}
}
