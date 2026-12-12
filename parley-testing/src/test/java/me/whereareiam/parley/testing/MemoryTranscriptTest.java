package me.whereareiam.parley.testing;

import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MemoryTranscriptTest {
	private static final Speaker ANN = new Speaker("1", "Ann");

	@Test
	void theLatestUtterances_AreReturnedOldestFirstPerScope() {
		MemoryTranscript transcript = new MemoryTranscript();
		transcript.record(ChatScope.channel("a"), Utterance.member(ANN, "one"));
		transcript.record(ChatScope.channel("a"), Utterance.member(ANN, "two"));
		transcript.record(ChatScope.channel("a"), Utterance.member(ANN, "three"));
		transcript.record(ChatScope.channel("b"), Utterance.member(ANN, "elsewhere"));

		assertEquals(List.of(Utterance.member(ANN, "two"), Utterance.member(ANN, "three")), transcript.recent(ChatScope.channel("a"), 2));
		assertEquals(List.of(), transcript.recent(ChatScope.member("1"), 5));
	}
}
