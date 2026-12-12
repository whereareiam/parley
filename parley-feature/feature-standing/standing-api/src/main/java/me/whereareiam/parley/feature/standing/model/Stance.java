package me.whereareiam.parley.feature.standing.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * How an agent regards a member.
 */
@Value
public class Stance {
	/**
	 * The member's points.
	 */
	int points;

	/**
	 * The name of the band the points fall in, such as {@code warm}.
	 */
	@NotNull String band;
}
