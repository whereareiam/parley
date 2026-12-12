package me.whereareiam.parley.feature.clock;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClockFeatureTest {
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), new Speaker("1", "Ann"), "what time is it?");

	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-12T20:40:00Z"), ZoneOffset.UTC);

	private final Tool now = new ClockFeature(CLOCK, ZoneId.of("Europe/Berlin")).contribute(EXCHANGE).getTools().getFirst();

	@Test
	void now_IsInTheHostsZoneOrTheOneNamed() {
		assertEquals("Saturday 12 December 2026, 21:40 CET (Europe/Berlin)", now.getAction().run(new TestArguments(Map.of())));
		assertEquals("Saturday 12 December 2026, 23:40 MSK (Europe/Moscow)",
				now.getAction().run(new TestArguments(Map.of("zone", "Europe/Moscow"))));
	}

	@Test
	void aZoneThatDoesNotExist_IsAMistake() {
		assertThrows(ToolArgumentException.class, () -> now.getAction().run(new TestArguments(Map.of("zone", "Mars/Olympus"))));
	}
}
