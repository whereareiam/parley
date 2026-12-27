package me.whereareiam.parley.live;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.parley.Agent;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.Parley;
import me.whereareiam.parley.Transcript;
import me.whereareiam.parley.feature.standing.points.ImpressionJudges;
import me.whereareiam.parley.judge.Classifier;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.judge.Category;
import me.whereareiam.parley.model.judge.ClassifierSettings;
import me.whereareiam.parley.model.judge.JudgeSettings;
import me.whereareiam.parley.model.judge.ListenSettings;
import me.whereareiam.parley.model.provider.ChainModel;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.provider.anthropic.AnthropicProtocol;
import me.whereareiam.parley.testing.MemoryTranscript;
import me.whereareiam.parley.type.Effort;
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
 * when not given, and it thinks as {@code PARLEY_LIVE_EFFORT} says, not at all when not given. The key is never printed.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class LiveParley {
	/**
	 * The model the suite asks.
	 */
	static final String MODEL = Objects.requireNonNullElse(System.getenv("PARLEY_LIVE_MODEL"), "claude-haiku-5-5");

	/**
	 * How far it thinks.
	 */
	private static final Thinking THINKING = Thinking.of(
			Effort.valueOf(Objects.requireNonNullElse(System.getenv("PARLEY_LIVE_EFFORT"), "OFF")));

	/**
	 * The chain's real model.
	 */
	public static final ModelReference REAL = new ModelReference("claude", MODEL);

	/**
	 * Builds an agent of the live chain.
	 *
	 * @param instructions who it is and how it answers
	 * @param transcript   where its history comes from
	 * @param features     what it has besides its chain
	 * @return the agent
	 */
	public static @NotNull Agent agent(@NotNull String instructions, @NotNull Transcript transcript, @NotNull List<AgentFeature> features) {
		return parley().agent(AgentSettings.builder().name("Yui").chain("live").instructions(instructions).build(), transcript, features);
	}

	/**
	 * Builds an agent of one model alone, whose answers are short.
	 *
	 * @param model        the model, and how far it thinks
	 * @param maxReply     the most tokens of an answer, its thinking aside
	 * @param instructions who it is and how it answers
	 * @param features     what it has besides its chain
	 * @return the agent
	 */
	public static @NotNull Agent agent(@NotNull ChainModel model, int maxReply, @NotNull String instructions,
			@NotNull List<AgentFeature> features) {
		AgentSettings settings = AgentSettings.builder().name("Yui").chain("live").instructions(instructions).maxReply(maxReply).build();

		return parley(List.of(model)).agent(settings, new MemoryTranscript(), features);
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

	/**
	 * Builds a classifier of the live chain.
	 *
	 * @param instructions what the texts are
	 * @param categories the categories, the gravest first
	 * @return the classifier
	 */
	static @NotNull Classifier classifier(@NotNull String instructions, @NotNull List<Category> categories) {
		return parley().classifier(ClassifierSettings.builder().chain("live").instructions(instructions).categories(categories).build());
	}

	private static Parley parley() {
		return parley(List.of(new ChainModel(new ModelReference("refused", MODEL), THINKING), new ChainModel(REAL, THINKING)));
	}

	private static Parley parley(List<ChainModel> models) {
		ParleySettings settings = new ParleySettings(
				List.of(ProviderSettings.builder().name("refused").protocol("anthropic").key("sk-ant-refused").maxTokens(2048).build(),
						ProviderSettings.builder().name("claude").protocol("anthropic").key(key()).maxTokens(2048).build()),
				List.of(new ChainSettings("live", models)),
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
