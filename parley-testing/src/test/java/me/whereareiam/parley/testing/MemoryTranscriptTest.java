package me.whereareiam.parley.testing;

import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemoryTranscriptTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Instant NOON = Instant.parse("2026-12-13T12:00:00Z");

	@Test
	void theLatestUtterances_AreReturnedOldestFirstPerScope() {
		MemoryTranscript transcript = new MemoryTranscript();
		transcript.record(ChatScope.channel("a"), Utterance.member(ANN, "one", NOON));
		transcript.record(ChatScope.channel("a"), Utterance.member(ANN, "two", NOON));
		transcript.record(ChatScope.channel("a"), Utterance.member(ANN, "three", NOON));
		transcript.record(ChatScope.channel("b"), Utterance.member(ANN, "elsewhere", NOON));

		List<Utterance> latest = transcript.recent(asked(ChatScope.channel("a")), 2);

		assertEquals(List.of(Utterance.member(ANN, "two", NOON), Utterance.member(ANN, "three", NOON)), latest);
		assertEquals(List.of(), transcript.recent(asked(ChatScope.member("1")), 5));
	}

	private static Exchange asked(ChatScope scope) {
		return new Exchange("m", scope, ANN, "?");
	}
}
