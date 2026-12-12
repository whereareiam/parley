package me.whereareiam.parley.feature.standing.points.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * A band of points and the tone it asks of the agent.
 */
@Value
public class Band {
	/**
	 * The band's name, such as {@code cold}.
	 */
	@NotNull String name;

	/**
	 * The highest points in the band; the bands are read lowest first.
	 */
	int upTo;

	/**
	 * How the agent talks to a member in the band, as the model is told.
	 */
	@NotNull String instruction;
}
