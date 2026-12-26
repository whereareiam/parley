package me.whereareiam.parley.live;

import me.whereareiam.parley.Agent;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("live")
class HistoryTest {
	private static final ChatScope GENERAL = ChatScope.channel("general");

	@Test
	void anAgent_FollowsWhoSaidWhatInASharedChannel() {
		MemoryTranscript transcript = new MemoryTranscript();
		Instant now = Instant.now();
		transcript.record(GENERAL, Utterance.member(new Speaker("2", "Bob"), "I just finished building my castle in the snow biome!", now));
		transcript.record(GENERAL, Utterance.member(new Speaker("1", "Ann"), "Nice, mine is still a dirt hut lol", now));
		Agent agent = LiveParley.agent("You are Yui, a friendly Discord bot. Answer in one or two sentences.", transcript, List.of());

		String reply = agent.respond(new Exchange("3", GENERAL, new Speaker("3", "Carl"), "Yui, what did Bob build, and where?")).getText();

		String lower = reply.toLowerCase(Locale.ROOT);
		assertTrue(lower.contains("castle") && lower.contains("snow"), reply);
	}

	@Test
	void anAgent_ReadsAThoughtWrittenInTwoMessages() {
		MemoryTranscript transcript = new MemoryTranscript();
		Speaker ann = new Speaker("1", "Ann");
		transcript.record(GENERAL, Utterance.member(ann, "I passed my driving test today", Instant.now()));
		Agent agent = LiveParley.agent("You are Yui, a friendly Discord bot. Answer in one or two sentences.", transcript, List.of());

		String reply = agent.respond(new Exchange("2", GENERAL, ann, "cool, right Yui?")).getText();

		String lower = reply.toLowerCase(Locale.ROOT);
		assertTrue(lower.contains("driv") || lower.contains("congrat") || lower.contains("road") || lower.contains("test"), reply);
	}
}
