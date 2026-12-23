package me.whereareiam.parley.feature.standing.points;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.standing.model.Regard;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandingFeatureTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), ANN, "you are useless");

	private final MapStore store = new MapStore();
	private final StandingFeature feature = new StandingFeature(new PointsStanding(PointsStandingTest.SETTINGS, store,
			Clock.fixed(PointsStandingTest.NOON, ZoneOffset.UTC)));

	@Test
	void theModel_IsToldTheMembersBandInItsWords() {
		regarded(-30, null);

		Contribution contribution = feature.contribute(EXCHANGE);

		assertTrue(contribution.getInstructions().getFirst().startsWith("How you regard Ann (cold): Be cool and short."));
		assertEquals(StandingFeature.TOOL, contribution.getTools().getFirst().getSpecification().name());
	}

	@Test
	void theTool_MovesTheMembersPoints() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		assertEquals("Noted.", tool.getAction().run(new TestArguments(Map.of("delta", -3, "reason", "rude"))));
		assertEquals(-3, points());
	}

	@Test
	void aDeltaOutOfRange_IsAMistakeForTheModel() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		ToolArgumentException mistake = assertThrows(ToolArgumentException.class,
				() -> tool.getAction().run(new TestArguments(Map.of("delta", -40, "reason", "rude"))));

		assertEquals("delta must be from -5 to 5.", mistake.getMessage());
		assertTrue(store.regard("1").isEmpty());
	}

	@Test
	void aGrudge_CanEndWithAnApologyThatCountsOnce() {
		regarded(-80, null);
		Contribution contribution = feature.contribute(EXCHANGE);

		String answer = tool(contribution, StandingFeature.FORGIVE).getAction().run(new TestArguments(Map.of("reason", "means it")));
		tool(contribution, StandingFeature.TOOL).getAction().run(new TestArguments(Map.of("delta", 5, "reason", "sorry")));

		assertTrue(answer.contains("How you regard Ann (cold): Be cool and short."), answer);
		assertEquals(-20, points());
	}

	@Test
	void withoutAGrudge_NoApologyIsOffered() {
		assertEquals(List.of(StandingFeature.TOOL), tools(feature.contribute(EXCHANGE)));
	}

	@Test
	void afterForgivingRecently_TheModelIsToldNotToSayItForgives() {
		regarded(-80, PointsStandingTest.NOON);

		Contribution contribution = feature.contribute(EXCHANGE);

		assertEquals(List.of(StandingFeature.TOOL), tools(contribution));
		assertTrue(contribution.getInstructions().getFirst().contains("do not say that you forgive them"));
	}

	private void regarded(int points, Instant forgivenAt) {
		store.save("1", new Regard(points, PointsStandingTest.NOON, forgivenAt));
	}

	private int points() {
		return store.regard("1").orElseThrow().getPoints();
	}

	private static List<String> tools(Contribution contribution) {
		return contribution.getTools().stream().map(tool -> tool.getSpecification().name()).toList();
	}

	private static Tool tool(Contribution contribution, String name) {
		return contribution.getTools().stream().filter(tool -> tool.getSpecification().name().equals(name)).findFirst().orElseThrow();
	}
}
