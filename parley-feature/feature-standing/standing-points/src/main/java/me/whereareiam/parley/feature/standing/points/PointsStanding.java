package me.whereareiam.parley.feature.standing.points;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.standing.Standing;
import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.feature.standing.model.Regard;
import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.feature.standing.points.model.Band;
import me.whereareiam.parley.feature.standing.points.model.GrudgeSettings;
import me.whereareiam.parley.feature.standing.points.model.PointsSettings;
import me.whereareiam.parley.model.chat.Speaker;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/**
 * Standing by points: each member has points between the settings' bounds, kept in the host's store, and the band
 * they fall in names the stance. Points below zero are a grudge, which fades with time and ends with an accepted apology,
 * as the settings say.
 */
@RequiredArgsConstructor
public final class PointsStanding implements Standing {
	private static final long DAY = Duration.ofDays(1).toMillis();

	private final @NotNull PointsSettings settings;
	private final @NotNull StandingStore store;
	private final @NotNull Clock clock;

	@Override
	public @NotNull Stance stanceOf(@NotNull Speaker speaker) {
		return stance(now(speaker).getPoints());
	}

	@Override
	public synchronized @NotNull Stance adjust(@NotNull Speaker speaker, int delta) {
		Regard now = now(speaker);
		int step = Math.clamp(delta, -settings.getMaxDelta(), settings.getMaxDelta());
		int points = bounded(now.getPoints() + step);
		store.save(speaker.getId(), new Regard(points, now.getSince(), now.getForgivenAt()));

		return stance(points);
	}

	@Override
	public synchronized @NotNull Optional<Stance> forgive(@NotNull Speaker speaker) {
		if (apology(speaker) != Apology.ACCEPTABLE) return Optional.empty();

		int points = forgiven().orElseThrow().getUpTo();
		Instant at = clock.instant();
		store.save(speaker.getId(), new Regard(points, at, at));

		return Optional.of(stance(points));
	}

	/**
	 * What an apology of a member would do now.
	 *
	 * @param speaker the member
	 * @return whether it can be accepted
	 */
	@NotNull Apology apology(@NotNull Speaker speaker) {
		Regard now = now(speaker);
		boolean grudge = forgiven().filter(band -> band(now.getPoints()).getUpTo() < band.getUpTo()).isPresent();
		if (!grudge) return Apology.NOTHING_TO_FORGIVE;

		Instant last = now.getForgivenAt();
		boolean recent = last != null && clock.instant().isBefore(last.plus(settings.getGrudges().getForgiveEvery()));

		return recent ? Apology.TOO_SOON : Apology.ACCEPTABLE;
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

	private Optional<Band> forgiven() {
		GrudgeSettings grudges = settings.getGrudges();

		return settings.getBands().stream().filter(band -> band.getName().equals(grudges.getForgiven())).findFirst();
	}

	// What is kept of the member, with what faded since. Only whole points fade, and the time towards the next one stays
	// counted, so a grudge fades just as fast against a member who writes all day.
	private Regard now(Speaker speaker) {
		Instant at = clock.instant();
		Regard kept = store.regard(speaker.getId()).orElseGet(() -> new Regard(0, at, null));
		int points = bounded(kept.getPoints());
		int fade = settings.getGrudges().getFade();
		if (points >= 0 || fade == 0) return new Regard(points, at, kept.getForgivenAt());

		long passed = Math.max(0, Duration.between(kept.getSince(), at).toMillis());
		long faded = passed * fade / DAY;
		if (points + faded >= 0) return new Regard(bounded(0), at, kept.getForgivenAt());

		return new Regard((int) (points + faded), kept.getSince().plusMillis(faded * DAY / fade), kept.getForgivenAt());
	}

	private Stance stance(int points) {
		return new Stance(points, band(points).getName());
	}

	private int bounded(int points) {
		return Math.clamp(points, settings.getLowest(), settings.getHighest());
	}
}
