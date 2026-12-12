package me.whereareiam.parley.model.provider;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * One model of one provider, written {@code provider/model} in settings, such as {@code claude/claude-opus-5-5}.
 */
@Value
public class ModelReference {
	/**
	 * The provider's name in the settings.
	 */
	@NotNull String provider;

	/**
	 * The model's id at the provider, which may itself contain slashes.
	 */
	@NotNull String model;

	/**
	 * Reads a reference written {@code provider/model}.
	 *
	 * @param written the reference
	 * @return the reference
	 * @throws IllegalArgumentException when it has no provider or no model
	 */
	public static @NotNull ModelReference parse(@NotNull String written) {
		int slash = written.indexOf('/');
		if (slash <= 0 || slash == written.length() - 1)
			throw new IllegalArgumentException("'" + written + "' is not written provider/model");

		return new ModelReference(written.substring(0, slash), written.substring(slash + 1));
	}

	/**
	 * The reference as settings write it.
	 *
	 * @return {@code provider/model}
	 */
	@Override
	public @NotNull String toString() {
		return provider + "/" + model;
	}
}
