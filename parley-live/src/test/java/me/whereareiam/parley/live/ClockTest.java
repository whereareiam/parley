package me.whereareiam.parley.live;

import me.whereareiam.parley.feature.clock.ClockFeature;
import me.whereareiam.parley.model.answer.Reply;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("live")
class ClockTest {
	@Test
	void aQuestionAboutTheDate_IsAnsweredWithTheClock() {
		Clock clock = Clock.fixed(Instant.parse("2031-03-14T09:00:00Z"), ZoneOffset.UTC);
		ClockFeature feature = new ClockFeature(clock, ZoneId.of("Europe/Berlin"));

		Reply reply = LiveParley.agent("You are Yui, a Discord bot. Answer in one sentence.", new MemoryTranscript(), List.of(feature))
				.respond(new Exchange("1", ChatScope.channel("general"), new Speaker("1", "Ann"), "What is today's date?"));

		assertTrue(reply.getTools().stream().anyMatch(use -> use.getName().equals("now")), reply.getTools().toString());
		assertTrue(reply.getText().contains("14") && reply.getText().contains("2031"), reply.getText());
	}
}
