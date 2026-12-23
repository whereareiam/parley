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
	 * How points below zero heal.
	 */
	@NotNull GrudgeSettings grudges;

	/**
	 * Creates the settings, with the bands sorted lowest first.
	 *
	 * @param lowest   the lowest points a member can have
	 * @param highest  the highest points a member can have
	 * @param maxDelta the most one message can move a member's points, either way
	 * @param bands    the bands, which together must reach the highest points
	 * @param grudges  how points below zero heal
	 * @throws IllegalArgumentException when the bounds are reversed, the bands do not reach the highest points, or an apology
	 *                                  lifts to a band that is not among them or reaches 0
	 */
	public PointsSettings(int lowest, int highest, int maxDelta, @NotNull List<Band> bands, @NotNull GrudgeSettings grudges) {
		if (lowest >= highest || maxDelta <= 0)
			throw new IllegalArgumentException("Points need lowest < highest and a positive maxDelta, not "
					+ lowest + ", " + highest + ", " + maxDelta);

		this.lowest = lowest;
		this.highest = highest;
		this.maxDelta = maxDelta;
		this.bands = bands.stream().sorted(Comparator.comparingInt(Band::getUpTo)).toList();
		if (this.bands.isEmpty() || this.bands.getLast().getUpTo() < highest)
			throw new IllegalArgumentException("The bands must reach the highest points, " + highest);

		this.grudges = grudges;
		String forgiven = grudges.getForgiven();
		if (forgiven != null && this.bands.stream().noneMatch(band -> band.getName().equals(forgiven) && band.getUpTo() < 0))
			throw new IllegalArgumentException("An apology lifts to the band " + forgiven + ", which is not a band below 0");
	}
}
