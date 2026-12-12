package me.whereareiam.parley.feature.standing.points;

import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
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

		assertEquals("Noted.", tool.getAction().run("{\"delta\":-3,\"reason\":\"rude\"}"));
		assertEquals(-3, points.get("1"));
	}

	@Test
	void argumentsTheToolCannotRead_AreAnsweredInWords() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		assertTrue(tool.getAction().run("{\"delta\":\"lots\"}").startsWith("delta must be"));
		assertTrue(tool.getAction().run("not json").startsWith("The arguments are not JSON"));
		assertTrue(points.isEmpty());
	}
}
