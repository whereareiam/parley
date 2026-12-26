package me.whereareiam.parley.testing;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import me.whereareiam.parley.ChatProtocol;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A protocol named {@code scripted}, whose models are scripted models a test sets up by provider and model.
 */
public final class ScriptedProtocol implements ChatProtocol {
	private final Map<String, ScriptedModel> models = new ConcurrentHashMap<>();

	/**
	 * The scripted model of a provider's model, made the first time it is named.
	 *
	 * @param provider the provider's name
	 * @param model    the model's id
	 * @return the scripted model
	 */
	public @NotNull ScriptedModel model(@NotNull String provider, @NotNull String model) {
		return models.computeIfAbsent(provider + "/" + model, reference -> new ScriptedModel());
	}

	@Override
	public @NotNull String name() {
		return "scripted";
	}

	@Override
	public @NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model, @NotNull Thinking thinking) {
		return model(provider.getName(), model);
	}

	@Override
	public @NotNull List<String> balanceMarkers() {
		return List.of("balance is empty");
	}

	@Override
	public @NotNull Usage usage(@NotNull ChatResponse response) {
		return response.tokenUsage() instanceof ScriptedTokens tokens ? tokens.getUsage() : ChatProtocol.super.usage(response);
	}

	/**
	 * The thinking's room, so a test sees it in the most tokens of a request.
	 */
	@Override
	public int reserved(@NotNull Thinking thinking) {
		return thinking.getRoom();
	}
}
