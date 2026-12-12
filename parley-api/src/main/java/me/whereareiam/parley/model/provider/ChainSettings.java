package me.whereareiam.parley.model.provider;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * A chain: the models an agent asks, in order, until one answers.
 */
@Value
public class ChainSettings {
	/**
	 * The chain's name, which agents give.
	 */
	@NotNull String name;

	/**
	 * The models, first asked first.
	 */
	@NotNull List<ModelReference> models;

	/**
	 * Creates a chain's settings.
	 *
	 * @param name   the chain's name
	 * @param models the models, first asked first
	 */
	public ChainSettings(@NotNull String name, @NotNull List<ModelReference> models) {
		this.name = name;
		this.models = List.copyOf(models);
	}
}
