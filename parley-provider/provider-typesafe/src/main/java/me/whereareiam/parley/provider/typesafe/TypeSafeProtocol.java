package me.whereareiam.parley.provider.typesafe;

import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.judge.JudgeProtocol;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.net.URI;

/**
 * TypeSafe's protocol, named {@code typesafe} in provider settings: its System One models, such as {@code jev-latest},
 * answer questions about a chat's state far more cheaply than a chat model. It is not OpenAI's protocol, and has no
 * chat models.
 */
public final class TypeSafeProtocol implements JudgeProtocol {
	/**
	 * TypeSafe's own address, used when the provider names none.
	 */
	static final String ADDRESS = "https://api.typesafe.ai/v1";

	@Override
	public @NotNull String name() {
		return "typesafe";
	}

	@Override
	public @NotNull Judge judge(@NotNull ProviderSettings provider, @NotNull String model) {
		String address = provider.getUrl() == null ? ADDRESS : provider.getUrl();
		URI endpoint = URI.create(address.replaceAll("/+$", "") + "/systemone");

		return new SystemOneJudge(provider, model, endpoint);
	}
}
