package me.whereareiam.parley.common.judge;

import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.judge.Judgement;
import me.whereareiam.parley.model.judge.ListenSettings;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatListenJudgeTest {
	private static final ChatScope GENERAL = ChatScope.channel("general");
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Speaker BOB = new Speaker("2", "Bob");
	private static final Speaker YUI = new Speaker("Yui", "Yui");
	private static final Instant NOON = Instant.parse("2026-12-13T12:00:00Z");
	private static final String QUESTION = "Is the last message meant for Yui?";

	private final List<String> scenes = new ArrayList<>();
	private MemoryTranscript transcript;
	private double probability;

	@BeforeEach
	void setUp() {
		transcript = new MemoryTranscript();
		transcript.record(GENERAL, Utterance.member(ANN, "morning", NOON));
		transcript.record(GENERAL, Utterance.member(BOB, "hey yui, how are you?", NOON));
		transcript.record(GENERAL, Utterance.agent(YUI, "Great, thanks!", NOON));
	}

	@Test
	void theJudge_ReadsTheLastLinesAndTheMessageEachWithItsSpeaker() {
		probability = 0.9;

		judge(0.5, 2).judge(new Exchange("m4", GENERAL, BOB, "what are you up to?"));

		assertEquals(List.of("Bob: hey yui, how are you?\nYui: Great, thanks!\nBob: what are you up to?"), scenes);
	}

	@Test
	void aMessage_IsMeantWhenTheProbabilityReachesTheThreshold() {
		probability = 0.5;

		Judgement judgement = judge(0.5, 8).judge(new Exchange("m4", GENERAL, BOB, "and you?"));

		assertTrue(judgement.isMeant());
		assertEquals(0.5, judgement.getProbability());
		assertEquals(Usage.builder().input(40).output(1).build(), judgement.getUsage());
	}

	@Test
	void aMessage_IsNotMeantBelowTheThreshold() {
		probability = 0.69;

		assertFalse(judge(0.7, 8).judge(new Exchange("m4", GENERAL, ANN, "Bob, lunch?")).isMeant());
	}

	@Test
	void withoutLines_TheJudgeReadsTheMessageAlone() {
		probability = 0.1;

		judge(0.5, 0).judge(new Exchange("m4", GENERAL, ANN, "Bob, lunch?"));

		assertEquals(List.of("Ann: Bob, lunch?"), scenes);
	}

	private ChatListenJudge judge(double threshold, int lines) {
		ListenSettings settings = ListenSettings.builder().judge("jev").question(QUESTION).threshold(threshold).lines(lines).build();

		return new ChatListenJudge(settings, (scene, question) -> {
			scenes.add(scene);
			assertEquals(QUESTION, question);
			return new Estimate(probability, Usage.builder().input(40).output(1).build());
		}, transcript);
	}
}
