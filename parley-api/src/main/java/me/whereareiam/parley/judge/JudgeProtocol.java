package me.whereareiam.parley.judge;

import me.whereareiam.parley.ProviderProtocol;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

/**
 * The protocol of an API that judges, such as TypeSafe's: it builds the judge of one model of a provider.
 */
public interface JudgeProtocol extends ProviderProtocol {
	/**
	 * Builds the judge of one model of a provider. It retries nothing.
	 *
	 * @param provider the provider's settings
	 * @param model    the model's id at the provider
	 * @return the judge
	 */
	@NotNull Judge judge(@NotNull ProviderSettings provider, @NotNull String model);
}
