package me.whereareiam.parley.model.provider;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * One model of a chain, and how far it thinks there. The same model may think differently in another chain.
 */
@Value
public class ChainModel {
	/**
	 * The model.
	 */
	@NotNull ModelReference reference;

	/**
	 * How far it thinks before it answers.
	 */
	@NotNull Thinking thinking;

	/**
	 * Reads a model written {@code provider/model}, which thinks as far as it does by itself.
	 *
	 * @param written the reference
	 * @return the chain's model
	 * @throws IllegalArgumentException when it has no provider or no model
	 */
	public static @NotNull ChainModel parse(@NotNull String written) {
		return parse(written, Thinking.modelDefault());
	}

	/**
	 * Reads a model written {@code provider/model}.
	 *
	 * @param written  the reference
	 * @param thinking how far it thinks before it answers
	 * @return the chain's model
	 * @throws IllegalArgumentException when it has no provider or no model
	 */
	public static @NotNull ChainModel parse(@NotNull String written, @NotNull Thinking thinking) {
		return new ChainModel(ModelReference.parse(written), thinking);
	}
}
