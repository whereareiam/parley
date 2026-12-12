package me.whereareiam.parley.provider.openai;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import me.whereareiam.parley.ProviderProtocol;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * OpenAI's protocol, named {@code openai} in provider settings: OpenAI's own API, or a reseller's at its own
 * address.
 */
public final class OpenAiProtocol implements ProviderProtocol {
	@Override
	public @NotNull String name() {
		return "openai";
	}

	@Override
	public @NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model) {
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
}
