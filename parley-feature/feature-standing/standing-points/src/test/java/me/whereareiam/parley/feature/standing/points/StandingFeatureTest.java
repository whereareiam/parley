package me.whereareiam.parley.feature.standing.points;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandingFeatureTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), ANN, "you are useless");

	private final Map<String, Integer> points = new HashMap<>();
	private StandingFeature feature;

	@BeforeEach
	void setUp() {
		StandingStore store = new StandingStore() {
			@Override
			public int points(String speakerId) {
				return points.getOrDefault(speakerId, 0);
			}

			@Override
			public void save(String speakerId, int value) {
				points.put(speakerId, value);
			}
		};
		feature = new StandingFeature(new PointsStanding(PointsStandingTest.SETTINGS, store));
	}

	@Test
	void theModel_IsToldTheMembersBandInItsWords() {
		points.put("1", -30);

		Contribution contribution = feature.contribute(EXCHANGE);

		assertTrue(contribution.getInstructions().getFirst().startsWith("How you regard Ann (cold): Be cool and short."));
		assertEquals(StandingFeature.TOOL, contribution.getTools().getFirst().getSpecification().name());
	}

	@Test
	void theTool_MovesTheMembersPoints() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		assertEquals("Noted.", tool.getAction().run(new TestArguments(Map.of("delta", -3, "reason", "rude"))));
		assertEquals(-3, points.get("1"));
	}

	@Test
	void aDeltaOutOfRange_IsAMistakeForTheModel() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		ToolArgumentException mistake = assertThrows(ToolArgumentException.class,
				() -> tool.getAction().run(new TestArguments(Map.of("delta", -40, "reason", "rude"))));

		assertEquals("delta must be from -5 to 5.", mistake.getMessage());
		assertTrue(points.isEmpty());
	}
}
