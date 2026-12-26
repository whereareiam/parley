package me.whereareiam.parley.provider.anthropic;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.http.client.SuccessfulHttpResponse;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.anthropic.AnthropicChatResponseMetadata;
import dev.langchain4j.model.anthropic.AnthropicTokenUsage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import me.whereareiam.parley.ChatProtocol;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.type.ContentKind;
import me.whereareiam.parley.type.Effort;
import me.whereareiam.parley.type.Ending;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.StreamSupport;

/**
 * The Claude API's protocol, named {@code anthropic} in provider settings. Instructions are cached, since they repeat with every
 * message, and the model's thinking is sent back with tool results, as the API requires. The API counts thinking against the
 * most tokens of a request, so the request's most is the answer's, with the thinking's room on top. Why a model stopped and
 * whether it thought are read from the API's own response, which tells a refusal apart and leaves out most models' thinking.
 */
public final class AnthropicProtocol implements ChatProtocol {
	private static final ObjectMapper JSON = new ObjectMapper();
	private static final Set<String> THINKING_BLOCKS = Set.of("thinking", "redacted_thinking");

	@Override
	public @NotNull String name() {
		return "anthropic";
	}

	@Override
	public @NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model, @NotNull Thinking thinking) {
		AnthropicChatModel.AnthropicChatModelBuilder builder = AnthropicChatModel.builder()
				.apiKey(provider.getKey())
				.modelName(model)
				.timeout(provider.getTimeout())
				.maxTokens(provider.getMaxTokens() + reserved(thinking))
				.maxRetries(0)
				.cacheSystemMessages(true)
				.returnThinking(true)
				.sendThinking(true);
		think(builder, thinking.getEffort());
		if (provider.getUrl() != null)
			builder.baseUrl(provider.getUrl());

		return builder.build();
	}

	// A model's own default is asked for by naming none, since no type is taken by every model. LangChain4j has no setting for
	// the effort, so it goes in as a parameter of its own.
	private static void think(AnthropicChatModel.AnthropicChatModelBuilder builder, Effort effort) {
		switch (effort) {
			case MODEL_DEFAULT -> {
			}
			case OFF -> builder.thinkingType("disabled");
			case LOW, MEDIUM, HIGH, XHIGH, MAX -> builder.thinkingType("adaptive")
					.customParameters(Map.of("output_config", Map.of("effort", effort.getWord())));
		}
	}

	/**
	 * The Claude API answers 402 for a billing problem, and 400 or 429 naming the credit balance or a spend limit.
	 *
	 * @return the words
	 */
	@Override
	public @NotNull List<String> balanceMarkers() {
		return List.of("credit balance", "billing_error", "spend limit");
	}

	/**
	 * The API's {@code stop_reason}: {@code refusal} is a refusal, which LangChain4j does not tell apart, and
	 * {@code max_tokens} a cut-off; without the API's response, LangChain4j's finish reason says it.
	 */
	@Override
	public @NotNull Ending ending(@NotNull ChatResponse response) {
		return stopReason(response)
				.map(wire -> StopReason.of(wire).map(StopReason::getEnding).orElse(Ending.OTHER))
				.orElseGet(() -> ChatProtocol.super.ending(response));
	}

	/**
	 * The Claude API counts what its cache served and what it kept in it beside its input tokens, not within them.
	 */
	@Override
	public @NotNull Usage usage(@NotNull ChatResponse response) {
		Usage usage = ChatProtocol.super.usage(response);
		if (!(response.tokenUsage() instanceof AnthropicTokenUsage tokens)) return usage;

		return usage.toBuilder()
				.cacheRead(Objects.requireNonNullElse(tokens.cacheReadInputTokens(), 0))
				.cacheWritten(Objects.requireNonNullElse(tokens.cacheCreationInputTokens(), 0))
				.build();
	}

	/**
	 * Most models answer with a thinking block whose text is empty, so the API's own blocks say whether the model thought.
	 */
	@Override
	public @NotNull Set<ContentKind> content(@NotNull ChatResponse response) {
		Set<ContentKind> content = ChatProtocol.super.content(response);
		if (body(response).map(AnthropicProtocol::thought).orElse(false)) content.add(ContentKind.THINKING);

		return content;
	}

	/**
	 * The thinking's room, on top of the answer's most tokens.
	 */
	@Override
	public int reserved(@NotNull Thinking thinking) {
		return thinking.getRoom();
	}

	private static boolean thought(JsonNode body) {
		return StreamSupport.stream(body.path("content").spliterator(), false)
				.map(block -> block.path("type").asText())
				.anyMatch(THINKING_BLOCKS::contains);
	}

	private static Optional<String> stopReason(ChatResponse response) {
		return body(response).map(body -> body.path("stop_reason").textValue());
	}

	// The API's own response; empty when LangChain4j kept none, or none that can be read.
	private static Optional<JsonNode> body(ChatResponse response) {
		if (!(response.metadata() instanceof AnthropicChatResponseMetadata metadata)) return Optional.empty();

		SuccessfulHttpResponse raw = metadata.rawHttpResponse();
		if (raw == null || raw.body() == null) return Optional.empty();

		try {
			return Optional.of(JSON.readTree(raw.body()));
		} catch (JsonProcessingException unreadable) {
			return Optional.empty();
		}
	}
}
