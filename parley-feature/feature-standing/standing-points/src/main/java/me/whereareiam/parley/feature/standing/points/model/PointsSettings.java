package me.whereareiam.parley.feature.standing.points.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.Comparator;
import java.util.List;

/**
 * The bounds of members' points and their bands.
 */
@Value
public class PointsSettings {
	/**
	 * The lowest points a member can have.
	 */
	int lowest;

	/**
	 * The highest points a member can have.
	 */
	int highest;

	/**
	 * The most one message can move a member's points, either way.
	 */
	int maxDelta;

	/**
	 * The bands, lowest first, which together reach the highest points.
	 */
	@NotNull List<Band> bands;

	/**
	 * Creates the settings, with the bands sorted lowest first.
	 *
	 * @param lowest   the lowest points a member can have
	 * @param highest  the highest points a member can have
	 * @param maxDelta the most one message can move a member's points, either way
	 * @param bands    the bands, which together must reach the highest points
	 * @throws IllegalArgumentException when the bounds are reversed, or the bands do not reach the highest points
	 */
	public PointsSettings(int lowest, int highest, int maxDelta, @NotNull List<Band> bands) {
		if (lowest >= highest || maxDelta <= 0)
			throw new IllegalArgumentException("Points need lowest < highest and a positive maxDelta, not "
					+ lowest + ", " + highest + ", " + maxDelta);

		this.lowest = lowest;
		this.highest = highest;
		this.maxDelta = maxDelta;
		this.bands = bands.stream().sorted(Comparator.comparingInt(Band::getUpTo)).toList();
		if (this.bands.isEmpty() || this.bands.getLast().getUpTo() < highest)
			throw new IllegalArgumentException("The bands must reach the highest points, " + highest);
	}
}
