package me.whereareiam.parley.provider.anthropic;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.chat.ChatModel;
import me.whereareiam.parley.ProviderProtocol;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The Claude API's protocol, named {@code anthropic} in provider settings. Instructions are cached, since they repeat with every
 * message, and the model's thinking is sent back with tool results, as the API requires.
 */
public final class AnthropicProtocol implements ProviderProtocol {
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
				.maxTokens(provider.getMaxTokens())
				.maxRetries(0)
				.cacheSystemMessages(true)
				.returnThinking(true)
				.sendThinking(true);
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
}
