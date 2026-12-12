package me.whereareiam.parley.model.provider;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;

/**
 * How long a chain skips a provider or a model after it failed. A refused key and a missing model are skipped until
 * the chain is built again; a malformed request skips nothing.
 */
@Value
public class HealthSettings {
	/**
	 * After the provider did not answer or failed on its side.
	 */
	@NotNull Duration down;

	/**
	 * After the model's rate limit was reached and the provider named no time to wait.
	 */
	@NotNull Duration rateLimited;

	/**
	 * After the provider's balance ran out.
	 */
	@NotNull Duration outOfBalance;

	/**
	 * One minute down, one minute rate limited, thirty minutes out of balance.
	 *
	 * @return the defaults
	 */
	public static @NotNull HealthSettings defaults() {
		return new HealthSettings(Duration.ofMinutes(1), Duration.ofMinutes(1), Duration.ofMinutes(30));
	}
}
