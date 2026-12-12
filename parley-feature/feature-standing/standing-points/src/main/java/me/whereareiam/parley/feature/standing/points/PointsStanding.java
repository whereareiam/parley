package me.whereareiam.parley.feature.standing.points;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.standing.Standing;
import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.feature.standing.points.model.Band;
import me.whereareiam.parley.feature.standing.points.model.PointsSettings;
import me.whereareiam.parley.model.chat.Speaker;
import org.jetbrains.annotations.NotNull;

/**
 * Standing by points: each member has points between the settings' bounds, kept in the host's store, and the band
 * they fall in names the stance.
 */
@RequiredArgsConstructor
public final class PointsStanding implements Standing {
	private final @NotNull PointsSettings settings;
	private final @NotNull StandingStore store;

	@Override
	public @NotNull Stance stanceOf(@NotNull Speaker speaker) {
		return stance(bounded(store.points(speaker.getId())));
	}

	@Override
	public synchronized @NotNull Stance adjust(@NotNull Speaker speaker, int delta) {
		int step = Math.clamp(delta, -settings.getMaxDelta(), settings.getMaxDelta());
		int points = bounded(store.points(speaker.getId()) + step);
		store.save(speaker.getId(), points);

		return stance(points);
	}

	/**
	 * The band some points fall in.
	 *
	 * @param points the points
	 * @return the band
	 */
	@NotNull Band band(int points) {
		return settings.getBands().stream().filter(band -> points <= band.getUpTo()).findFirst().orElseThrow();
	}

	/**
	 * The most one message can move a member's points, either way.
	 *
	 * @return the most
	 */
	int maxDelta() {
		return settings.getMaxDelta();
	}

	private Stance stance(int points) {
		return new Stance(points, band(points).getName());
	}

	private int bounded(int points) {
		return Math.clamp(points, settings.getLowest(), settings.getHighest());
	}
}
