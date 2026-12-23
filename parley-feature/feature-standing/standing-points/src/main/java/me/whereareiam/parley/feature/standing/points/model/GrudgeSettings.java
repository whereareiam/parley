package me.whereareiam.parley.feature.standing.points.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * How points below zero, a grudge, heal: by themselves over time, and by an apology the agent accepts.
 */
@Value
public class GrudgeSettings {
	/**
	 * How many points a grudge loses in a day, up to 0; 0 when it lasts until the member makes up for it.
	 */
	int fade;

	/**
	 * The name of the band an accepted apology lifts a member to from a lower one, or {@code null} when an apology only counts
	 * as kind words.
	 */
	@Nullable String forgiven;

	/**
	 * How long after an accepted apology the agent accepts none from the same member.
	 */
	@NotNull Duration forgiveEvery;

	/**
	 * Creates the settings.
	 *
	 * @param fade         how many points a grudge loses in a day
	 * @param forgiven     the band an accepted apology lifts a member to, or {@code null} for none
	 * @param forgiveEvery how long after an accepted apology the agent accepts none from the same member
	 * @throws IllegalArgumentException when the fade or the time is negative
	 */
	public GrudgeSettings(int fade, @Nullable String forgiven, @NotNull Duration forgiveEvery) {
		if (fade < 0 || forgiveEvery.isNegative())
			throw new IllegalArgumentException("A grudge needs a fade and a forgiveEvery of 0 or more, not " + fade + ", " + forgiveEvery);

		this.fade = fade;
		this.forgiven = forgiven;
		this.forgiveEvery = forgiveEvery;
	}

	/**
	 * Grudges that last until the member's own words make up for them.
	 *
	 * @return the settings
	 */
	public static @NotNull GrudgeSettings lasting() {
		return new GrudgeSettings(0, null, Duration.ZERO);
	}
}
