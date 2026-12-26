package me.whereareiam.parley.provider.openai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiTokenUsage;
import me.whereareiam.parley.ChatProtocol;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.type.Effort;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * OpenAI's protocol, named {@code openai} in provider settings: OpenAI's own API, or a reseller's at its own
 * address.
 */
public final class OpenAiProtocol implements ChatProtocol {
	@Override
	public @NotNull String name() {
		return "openai";
	}

	@Override
	public @NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model, @NotNull Thinking thinking) {
		if (thinking.getEffort() != Effort.MODEL_DEFAULT)
			throw new IllegalArgumentException("The model '" + provider.getName() + "/" + model + "' is told to think "
					+ thinking.getEffort() + ", but the protocol 'openai' leaves thinking to the model");

		OpenAiChatModel.OpenAiChatModelBuilder builder = OpenAiChatModel.builder()
				.apiKey(provider.getKey())
				.modelName(model)
				.timeout(provider.getTimeout())
				.maxCompletionTokens(provider.getMaxTokens())
				.maxRetries(0);
		if (provider.getUrl() != null)
			builder.baseUrl(provider.getUrl());

		return builder.build();
	}

	/**
	 * OpenAI answers 429 with {@code insufficient_quota} when the balance ran out; resellers word it their own way,
	 * which their provider settings add.
	 *
	 * @return the words
	 */
	@Override
	public @NotNull List<String> balanceMarkers() {
		return List.of("insufficient_quota", "insufficient balance", "insufficient funds");
	}

	/**
	 * OpenAI counts what its cache served within its prompt tokens, so it is taken out of them. What it kept in its cache
	 * stays among them: the API does not say how that count relates to the others.
	 */
	@Override
	public @NotNull Usage usage(@NotNull ChatResponse response) {
		Usage usage = ChatProtocol.super.usage(response);
		if (!(response.tokenUsage() instanceof OpenAiTokenUsage tokens) || tokens.inputTokensDetails() == null) return usage;

		Integer cached = tokens.inputTokensDetails().cachedTokens();
		if (cached == null) return usage;

		return usage.toBuilder().input(usage.getInput() - cached).cacheRead(cached).build();
	}
}
