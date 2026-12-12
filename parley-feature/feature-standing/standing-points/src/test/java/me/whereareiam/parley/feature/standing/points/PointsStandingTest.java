package me.whereareiam.parley.feature.standing.points;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.feature.standing.points.model.Band;
import me.whereareiam.parley.feature.standing.points.model.PointsSettings;
import me.whereareiam.parley.model.chat.Speaker;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PointsStandingTest {
	static final PointsSettings SETTINGS = new PointsSettings(-100, 100, 5, List.of(
			new Band("warm", 100, "Be warm."),
			new Band("angry", -60, "Be curt and annoyed."),
			new Band("cold", -20, "Be cool and short."),
			new Band("neutral", 19, "Be friendly.")
	));
	private static final Speaker ANN = new Speaker("1", "Ann");

	private Map<String, Integer> points;
	private PointsStanding standing;

	@BeforeEach
	void setUp() {
		points = new HashMap<>();
		standing = new PointsStanding(SETTINGS, new MapStore(points));
	}

	@Test
	void aMemberNeverSeen_IsNeutral() {
		assertEquals(new Stance(0, "neutral"), standing.stanceOf(ANN));
	}

	@Test
	void oneMessage_MovesThePointsByAtMostTheMostAllowed() {
		assertEquals(new Stance(-5, "neutral"), standing.adjust(ANN, -40));
		assertEquals(-5, points.get("1"));
	}

	@Test
	void thePoints_StayWithinTheBoundsAndPickTheirBand() {
		points.put("1", -98);

		assertEquals(new Stance(-100, "angry"), standing.adjust(ANN, -5));
		points.put("1", -20);
		assertEquals("cold", standing.stanceOf(ANN).getBand());
	}

	@Test
	void bandsThatDoNotReachTheHighestPoints_AreRefused() {
		assertThrows(IllegalArgumentException.class, () -> new PointsSettings(-10, 10, 2, List.of(new Band("low", 5, "x"))));
	}

	@RequiredArgsConstructor
	private static final class MapStore implements StandingStore {
		private final Map<String, Integer> points;

		@Override
		public int points(String speakerId) {
			return points.getOrDefault(speakerId, 0);
		}

		@Override
		public void save(String speakerId, int value) {
			points.put(speakerId, value);
		}
	}
}
