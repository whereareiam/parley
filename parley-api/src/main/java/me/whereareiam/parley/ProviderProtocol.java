package me.whereareiam.parley;

import dev.langchain4j.model.chat.ChatModel;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The protocol a provider's API speaks, such as the Claude API's or OpenAI's, which resellers speak too: it builds the
 * chat model of one model of a provider and says how such an API writes that a balance ran out.
 */
public interface ProviderProtocol {
	/**
	 * The protocol's name, as provider settings name it.
	 *
	 * @return the name, such as {@code anthropic}
	 */
	@NotNull String name();

	/**
	 * Builds the chat model of one model of a provider. It retries nothing: the chain decides what follows a failure.
	 *
	 * @param provider the provider's settings
	 * @param model    the model's id at the provider
	 * @return the chat model
	 */
	@NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model);

	/**
	 * Words in an error's body that mean the provider's balance or tokens ran out, in lower case. A provider's own
	 * settings may add more.
	 *
	 * @return the words
	 */
	@NotNull List<String> balanceMarkers();
}
