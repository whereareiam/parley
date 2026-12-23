package me.whereareiam.parley.feature.standing.points;

import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.feature.standing.model.Regard;
import me.whereareiam.parley.judge.ListenJudge;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.judge.Judgement;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StandingFeatureTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), ANN, "hello");

	private final MapStore store = new MapStore();
	private final PointsStanding standing = new PointsStanding(PointsStandingTest.SETTINGS, store,
			Clock.fixed(PointsStandingTest.NOON, ZoneOffset.UTC));
	private final List<String> asked = new ArrayList<>();

	@Test
	void theModel_IsToldTheMembersBandAndNothingOfTheRating() {
		regarded(5, null);

		Contribution contribution = contribute(0, 0, 0);

		assertEquals(List.of("How you regard Ann (neutral): Be friendly."), contribution.getInstructions());
		assertEquals(List.of(), contribution.getTools());
		assertEquals(5, points());
	}

	@Test
	void aHostileMessage_LowersThePointsBeforeTheAnswer() {
		regarded(-19, null);

		Contribution contribution = contribute(0.9, 0, 0);

		assertEquals(-24, points());
		assertTrue(contribution.getInstructions().getFirst().startsWith("How you regard Ann (cold)"), contribution.toString());
		assertEquals(List.of("hostile"), asked);
	}

	@Test
	void aKindMessage_RaisesThem_AndTheSurerTheMore() {
		contribute(0, 0, 0.6);
		assertEquals(3, points());

		contribute(0, 0, 1);
		assertEquals(8, points());
	}

	@Test
	void anApology_EndsAGrudgeAndCountsOnce() {
		regarded(-80, null);

		String told = contribute(0, 0.9, 0.9).getInstructions().getFirst();

		assertEquals(-20, points());
		assertTrue(told.startsWith("How you regard Ann (cold)") && told.contains("you forgive them: tell them so"), told);
		assertEquals(List.of("hostile", "apology"), asked);
	}

	@Test
	void anApologyWithAnInsult_IsNotForgiven() {
		regarded(-80, null);

		String told = contribute(0.9, 0.9, 0).getInstructions().getFirst();

		assertEquals(-85, points());
		assertTrue(told.contains("You have not forgiven them"), told);
	}

	@Test
	void withoutAGrudge_NobodyAsksForAnApology() {
		contribute(0, 0.9, 0);

		assertEquals(List.of("hostile", "kind"), asked);
	}

	@Test
	void afterForgivingRecently_AnApologyOnlyCountsAsKindWords() {
		regarded(-80, PointsStandingTest.NOON);

		String told = contribute(0, 0.9, 0.8).getInstructions().getFirst();

		assertEquals(-76, points());
		assertTrue(told.contains("You forgave them only recently"), told);
		assertFalse(asked.contains("apology"));
	}

	@Test
	void whenAJudgeCannotAnswer_ThePointsStayAndTheAgentStillAnswers() {
		regarded(-80, null);
		ListenJudge failing = exchange -> {
			throw new JudgeFailedException("jev", "down");
		};

		Contribution contribution = new StandingFeature(standing, ImpressionJudges.of("Yui", question -> failing)).contribute(EXCHANGE);

		assertEquals(-80, points());
		assertTrue(contribution.getInstructions().getFirst().startsWith("How you regard Ann (angry)"), contribution.toString());
	}

	@Test
	void theTokensOfTheJudges_AreCounted() {
		assertEquals(20, contribute(0, 0, 0).getUsage().getInput());
	}

	@Test
	void theQuestions_NameTheAgent() {
		List<String> questions = new ArrayList<>();

		ImpressionJudges.of("Yui", question -> {
			questions.add(question);

			return judge("any", 0);
		});

		assertEquals(3, questions.size());
		assertTrue(questions.stream().allMatch(question -> question.contains("Yui") && !question.contains("{")), questions.toString());
	}

	private Contribution contribute(double hostile, double apology, double kind) {
		ImpressionJudges judges = new ImpressionJudges(judge("hostile", hostile), judge("apology", apology), judge("kind", kind));

		return new StandingFeature(standing, judges).contribute(EXCHANGE);
	}

	private ListenJudge judge(String name, double probability) {
		return exchange -> {
			asked.add(name);

			return new Judgement(probability >= 0.5, probability, Usage.builder().input(10).build());
		};
	}

	private void regarded(int points, Instant forgivenAt) {
		store.save("1", new Regard(points, PointsStandingTest.NOON, forgivenAt));
	}

	private int points() {
		return store.regard("1").orElseThrow().getPoints();
	}
}
