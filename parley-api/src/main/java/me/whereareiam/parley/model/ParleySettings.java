package me.whereareiam.parley.model;

import lombok.Value;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The providers and chains a host's agents share, and how long failures are skipped.
 */
@Value
public class ParleySettings {
	/**
	 * The providers.
	 */
	@NotNull List<ProviderSettings> providers;

	/**
	 * The chains of their models.
	 */
	@NotNull List<ChainSettings> chains;

	/**
	 * How long a chain skips what failed.
	 */
	@NotNull HealthSettings health;

	/**
	 * Creates the settings.
	 *
	 * @param providers the providers
	 * @param chains    the chains of their models
	 * @param health    how long a chain skips what failed
	 */
	public ParleySettings(@NotNull List<ProviderSettings> providers, @NotNull List<ChainSettings> chains, @NotNull HealthSettings health) {
		this.providers = List.copyOf(providers);
		this.chains = List.copyOf(chains);
		this.health = health;
	}
}
