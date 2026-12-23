package me.whereareiam.parley.live;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.parley.Agent;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.Parley;
import me.whereareiam.parley.Transcript;
import me.whereareiam.parley.feature.standing.points.ImpressionJudges;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.judge.JudgeSettings;
import me.whereareiam.parley.model.judge.ListenSettings;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.provider.anthropic.AnthropicProtocol;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * The live suite's Parley: a chain whose first provider has a key the Claude API refuses and whose second is real,
 * read from the file {@code PARLEY_LIVE_KEY_FILE} names. The model is {@code PARLEY_LIVE_MODEL}, Claude Haiku 5.5
 * when not given. The key is never printed.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class LiveParley {
	/**
	 * The model the suite asks.
	 */
	static final String MODEL = Objects.requireNonNullElse(System.getenv("PARLEY_LIVE_MODEL"), "claude-haiku-5-5");

	/**
	 * The chain's real model.
	 */
	static final ModelReference REAL = new ModelReference("claude", MODEL);

	/**
	 * Builds an agent of the live chain.
	 *
	 * @param instructions who it is and how it answers
	 * @param transcript   where its history comes from
	 * @param features     what it has besides its chain
	 * @return the agent
	 */
	static @NotNull Agent agent(@NotNull String instructions, @NotNull Transcript transcript, @NotNull List<AgentFeature> features) {
		return parley().agent(AgentSettings.builder().name("Yui").chain("live").instructions(instructions).build(), transcript, features);
	}

	/**
	 * Builds the judges of how a message to Yui came across, over the live chain.
	 *
	 * @param transcript the agent's history
	 * @return the judges
	 */
	static @NotNull ImpressionJudges impressions(@NotNull Transcript transcript) {
		Parley parley = parley();

		return ImpressionJudges.of("Yui", question -> parley.listenJudge(
				ListenSettings.builder().judge("live").question(question).build(), transcript));
	}

	private static Parley parley() {
		ParleySettings settings = new ParleySettings(
				List.of(ProviderSettings.builder().name("refused").protocol("anthropic").key("sk-ant-refused").maxTokens(2048).build(),
						ProviderSettings.builder().name("claude").protocol("anthropic").key(key()).maxTokens(2048).build()),
				List.of(new ChainSettings("live", List.of(new ModelReference("refused", MODEL), REAL))),
				List.of(JudgeSettings.chain("live", "live")),
				HealthSettings.defaults());

		return Parley.of(settings, List.of(new AnthropicProtocol()), Clock.systemUTC());
	}

	private static String key() {
		String file = System.getenv("PARLEY_LIVE_KEY_FILE");
		if (file == null || file.isBlank())
			throw new IllegalStateException("The live suite needs PARLEY_LIVE_KEY_FILE, a file holding the key");

		try {
			return Files.readString(Path.of(file)).strip();
		} catch (IOException exception) {
			throw new UncheckedIOException("The key file " + file + " cannot be read", exception);
		}
	}
}
