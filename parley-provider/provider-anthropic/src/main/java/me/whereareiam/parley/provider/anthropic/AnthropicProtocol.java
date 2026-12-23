package me.whereareiam.parley.provider.anthropic;

import com.fasterxml.jackson.core.JsonProcessingException;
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
import me.whereareiam.parley.type.Ending;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * The Claude API's protocol, named {@code anthropic} in provider settings. Instructions are cached, since they repeat with every
 * message, and the model's thinking is sent back with tool results, as the API requires. A model thinks only as far as
 * the provider's {@code thinking} allows, and not at all without it, since the API counts thinking against the most
 * tokens of a request: the request's most is the answer's, with the thinking on top. Why a model stopped is read from
 * the API's own {@code stop_reason}, which tells a refusal apart.
 */
public final class AnthropicProtocol implements ChatProtocol {
	private static final ObjectMapper JSON = new ObjectMapper();

	@Override
	public @NotNull String name() {
		return "anthropic";
	}

	@Override
	public @NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model) {
		AnthropicChatModel.AnthropicChatModelBuilder builder = AnthropicChatModel.builder()
				.apiKey(provider.getKey())
				.modelName(model)
				.timeout(provider.getTimeout())
				.maxTokens(provider.getMaxTokens() + reserved(provider))
				.maxRetries(0)
				.cacheSystemMessages(true)
				.returnThinking(true)
				.sendThinking(true);
		if (provider.getThinking() > 0) builder.thinkingType("enabled").thinkingBudgetTokens(provider.getThinking());
		else builder.thinkingType("disabled");
		if (provider.getUrl() != null)
			builder.baseUrl(provider.getUrl());

		return builder.build();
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
	 * The thinking the provider allows, on top of the answer's most tokens.
	 */
	@Override
	public int reserved(@NotNull ProviderSettings provider) {
		return Math.max(0, provider.getThinking());
	}

	private static Optional<String> stopReason(ChatResponse response) {
		if (!(response.metadata() instanceof AnthropicChatResponseMetadata metadata)) return Optional.empty();

		SuccessfulHttpResponse raw = metadata.rawHttpResponse();
		if (raw == null || raw.body() == null) return Optional.empty();

		try {
			return Optional.ofNullable(JSON.readTree(raw.body()).path("stop_reason").textValue());
		} catch (JsonProcessingException unreadable) {
			return Optional.empty();
		}
	}
}
