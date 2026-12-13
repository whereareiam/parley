package me.whereareiam.parley.model.judge;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A judge: either a model of a provider whose protocol judges, such as {@code typesafe/jev-latest}, or a chain whose
 * chat models are asked for yes or no, for a host without a judging provider.
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class JudgeSettings {
	/**
	 * The judge's name, which listen settings give.
	 */
	@NotNull String name;

	/**
	 * The judging model, or {@code null} for a judge over a chain.
	 */
	@Nullable ModelReference model;

	/**
	 * The chain's name, or {@code null} for a judging model.
	 */
	@Nullable String chain;

	/**
	 * A judge that is a model of a provider whose protocol judges.
	 *
	 * @param name  the judge's name
	 * @param model the model, such as {@code typesafe/jev-latest}
	 * @return the settings
	 */
	public static @NotNull JudgeSettings model(@NotNull String name, @NotNull ModelReference model) {
		return new JudgeSettings(name, model, null);
	}

	/**
	 * A judge that asks a chain's chat models for yes or no.
	 *
	 * @param name  the judge's name
	 * @param chain the chain's name
	 * @return the settings
	 */
	public static @NotNull JudgeSettings chain(@NotNull String name, @NotNull String chain) {
		return new JudgeSettings(name, null, chain);
	}
}
