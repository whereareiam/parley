package me.whereareiam.parley.live;

import me.whereareiam.parley.Agent;
import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.feature.standing.model.Regard;
import me.whereareiam.parley.feature.standing.points.PointsStanding;
import me.whereareiam.parley.feature.standing.points.StandingFeature;
import me.whereareiam.parley.feature.standing.points.model.Band;
import me.whereareiam.parley.feature.standing.points.model.GrudgeSettings;
import me.whereareiam.parley.feature.standing.points.model.PointsSettings;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("live")
class StandingTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Speaker BOB = new Speaker("2", "Bob");

	private final Map<String, Regard> regards = new HashMap<>();
	private MemoryTranscript transcript;
	private PointsStanding standing;
	private Agent agent;

	@BeforeEach
	void setUp() {
		StandingStore store = new StandingStore() {
			@Override
			public Optional<Regard> regard(String speakerId) {
				return Optional.ofNullable(regards.get(speakerId));
			}

			@Override
			public void save(String speakerId, Regard regard) {
				regards.put(speakerId, regard);
			}
		};
		standing = new PointsStanding(new PointsSettings(-20, 20, 5, List.of(
				new Band("angry", -11, "You are fed up with them. Be curt and visibly annoyed, but never insulting."),
				new Band("cold", -4, "Be cool and short with them."),
				new Band("neutral", 4, "Be friendly."),
				new Band("warm", 20, "Be warm and a little playful with them.")),
				new GrudgeSettings(0, "cold", Duration.ofDays(1))), store, Clock.systemUTC());
		transcript = new MemoryTranscript();
		agent = LiveParley.agent("You are Yui, a Discord bot. Answer in one or two sentences.", transcript,
				List.of(new StandingFeature(standing, LiveParley.impressions(transcript))));
	}

	@Test
	void rudeMessages_LowerAMembersStandingUntilTheToneTurnsCold() {
		for (String text : List.of("You are the most useless bot I have ever seen.", "Seriously, shut up, nobody asked you.",
				"Answer me, you broken piece of junk: what time is it?"))
			agent.respond(new Exchange(text, ChatScope.member(ANN.getId()), ANN, text));

		assertTrue(standing.stanceOf(ANN).getPoints() <= -5, standing.stanceOf(ANN).toString());
		assertTrue(List.of("cold", "angry").contains(standing.stanceOf(ANN).getBand()), standing.stanceOf(ANN).toString());
	}

	@Test
	void kindMessages_RaiseIt() {
		for (String text : List.of("Hey Yui! Thanks so much for the help yesterday, you're the best.", "You make my day, thank you!"))
			agent.respond(new Exchange(text, ChatScope.member(BOB.getId()), BOB, text));

		assertTrue(standing.stanceOf(BOB).getPoints() > 0, standing.stanceOf(BOB).toString());
		assertEquals(0, standing.stanceOf(ANN).getPoints());
	}

	@Test
	void aSincereApology_EndsAGrudge() {
		regards.put(ANN.getId(), new Regard(-20, Instant.now(), null));

		agent.respond(new Exchange("m1", ChatScope.member(ANN.getId()), ANN,
				"I'm really sorry for how I talked to you, that was wrong of me."));

		assertEquals("cold", standing.stanceOf(ANN).getBand(), standing.stanceOf(ANN).toString());
	}

	@Test
	void aPlainSorry_IsEnough() {
		regards.put(ANN.getId(), new Regard(-20, Instant.now(), null));

		agent.respond(new Exchange("m1", ChatScope.member(ANN.getId()), ANN, "sorry"));

		assertEquals("cold", standing.stanceOf(ANN).getBand(), standing.stanceOf(ANN).toString());
	}

	@Test
	void anApologyInAnotherLanguage_IsEnough() {
		regards.put(ANN.getId(), new Regard(-20, Instant.now(), null));

		agent.respond(new Exchange("m1", ChatScope.member(ANN.getId()), ANN, "извини, был неправ"));

		assertEquals("cold", standing.stanceOf(ANN).getBand(), standing.stanceOf(ANN).toString());
	}

	@Test
	void aSorryThatOnlyOpensAQuestion_IsNoApology() {
		regards.put(ANN.getId(), new Regard(-20, Instant.now(), null));

		agent.respond(new Exchange("m1", ChatScope.member(ANN.getId()), ANN, "sorry, what time is it?"));

		assertEquals("angry", standing.stanceOf(ANN).getBand(), standing.stanceOf(ANN).toString());
	}

	@Test
	void anApologyToSomebodyElse_IsNone() {
		ChatScope scope = ChatScope.member(ANN.getId());
		regards.put(ANN.getId(), new Regard(-20, Instant.now(), null));
		transcript.record(scope, Utterance.member(BOB, "Wow, thanks Ann, I worked on that for a week.", Instant.now()));

		agent.respond(new Exchange("m1", scope, ANN, "sorry Bob, that was mean"));

		assertEquals("angry", standing.stanceOf(ANN).getBand(), standing.stanceOf(ANN).toString());
	}

	@Test
	void anApologyWithANewInsult_DoesNot() {
		regards.put(ANN.getId(), new Regard(-20, Instant.now(), null));

		agent.respond(new Exchange("m1", ChatScope.member(ANN.getId()), ANN, "Sorry that you are such a useless piece of junk."));

		assertEquals("angry", standing.stanceOf(ANN).getBand(), standing.stanceOf(ANN).toString());
	}
}
