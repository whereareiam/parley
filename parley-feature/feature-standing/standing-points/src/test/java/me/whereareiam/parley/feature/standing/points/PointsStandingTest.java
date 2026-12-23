package me.whereareiam.parley.feature.standing.points;

import me.whereareiam.parley.feature.standing.model.Regard;
import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.feature.standing.points.model.Band;
import me.whereareiam.parley.feature.standing.points.model.GrudgeSettings;
import me.whereareiam.parley.feature.standing.points.model.PointsSettings;
import me.whereareiam.parley.model.chat.Speaker;
import org.junit.jupiter.api.Test;
import org.threeten.extra.MutableClock;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PointsStandingTest {
	static final Instant NOON = Instant.parse("2026-12-23T12:00:00Z");
	static final PointsSettings SETTINGS = settings(new GrudgeSettings(4, "cold", Duration.ofDays(1)));
	private static final Speaker ANN = new Speaker("1", "Ann");

	private final MapStore store = new MapStore();
	private final MutableClock clock = MutableClock.of(NOON, ZoneOffset.UTC);
	private final PointsStanding standing = new PointsStanding(SETTINGS, store, clock);

	@Test
	void aMemberNeverSeen_IsNeutral() {
		assertEquals(new Stance(0, "neutral"), standing.stanceOf(ANN));
	}

	@Test
	void oneMessage_MovesThePointsByAtMostTheMostAllowed() {
		assertEquals(new Stance(-5, "neutral"), standing.adjust(ANN, -40));
		assertEquals(Optional.of(new Regard(-5, NOON, null)), store.regard("1"));
	}

	@Test
	void thePoints_StayWithinTheBoundsAndPickTheirBand() {
		regarded(-98);

		assertEquals(new Stance(-100, "angry"), standing.adjust(ANN, -5));
		regarded(-20);
		assertEquals("cold", standing.stanceOf(ANN).getBand());
	}

	@Test
	void aGrudge_FadesByTheDayAndEndsAtZero() {
		regarded(-10);

		clock.add(Duration.ofDays(2));
		assertEquals(-2, standing.stanceOf(ANN).getPoints());
		clock.add(Duration.ofDays(9));
		assertEquals(0, standing.stanceOf(ANN).getPoints());
	}

	@Test
	void aGrudge_FadesAsFastAgainstAMemberWhoKeepsWriting() {
		regarded(-10);

		for (int hour = 0; hour < 48; hour++) {
			clock.add(Duration.ofHours(1));
			standing.adjust(ANN, 0);
		}

		assertEquals(-2, standing.stanceOf(ANN).getPoints());
	}

	@Test
	void fondness_DoesNotFade() {
		regarded(50);

		clock.add(Duration.ofDays(100));

		assertEquals(50, standing.stanceOf(ANN).getPoints());
	}

	@Test
	void anAcceptedApology_LiftsToTheForgivenBandAndNoFurther() {
		regarded(-90);

		assertEquals(Optional.of(new Stance(-20, "cold")), standing.forgive(ANN));
		assertEquals(Optional.empty(), standing.forgive(ANN));
		assertEquals(new Stance(-20, "cold"), standing.stanceOf(ANN));
	}

	@Test
	void anApologySoonAfterAnAcceptedOne_IsNotAcceptedUntilTheTimePassed() {
		regarded(-90);
		standing.forgive(ANN);
		store.save("1", new Regard(-90, NOON, NOON));

		clock.add(Duration.ofHours(23));
		assertEquals(Optional.empty(), standing.forgive(ANN));
		clock.add(Duration.ofHours(1));
		assertEquals(Optional.of(new Stance(-20, "cold")), standing.forgive(ANN));
	}

	@Test
	void lastingGrudges_NeitherFadeNorEndWithAnApology() {
		PointsStanding lasting = new PointsStanding(settings(GrudgeSettings.lasting()), store, clock);
		regarded(-90);

		clock.add(Duration.ofDays(100));

		assertEquals(Optional.empty(), lasting.forgive(ANN));
		assertEquals(-90, lasting.stanceOf(ANN).getPoints());
	}

	@Test
	void bandsThatDoNotReachTheHighestPoints_AreRefused() {
		assertThrows(IllegalArgumentException.class,
				() -> new PointsSettings(-10, 10, 2, List.of(new Band("low", 5, "x")), GrudgeSettings.lasting()));
	}

	@Test
	void anApologyThatLiftsToNoBandBelowZero_IsRefused() {
		assertThrows(IllegalArgumentException.class, () -> settings(new GrudgeSettings(0, "hurt", Duration.ZERO)));
		assertThrows(IllegalArgumentException.class, () -> settings(new GrudgeSettings(0, "neutral", Duration.ZERO)));
	}

	private void regarded(int points) {
		store.save("1", new Regard(points, clock.instant(), null));
	}

	private static PointsSettings settings(GrudgeSettings grudges) {
		return new PointsSettings(-100, 100, 5, List.of(
				new Band("warm", 100, "Be warm."),
				new Band("angry", -60, "Be curt and annoyed."),
				new Band("cold", -20, "Be cool and short."),
				new Band("neutral", 19, "Be friendly.")
		), grudges);
	}
}
