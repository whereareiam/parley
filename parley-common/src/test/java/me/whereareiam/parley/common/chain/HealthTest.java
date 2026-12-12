package me.whereareiam.parley.common.chain;

import me.whereareiam.parley.model.provider.Failure;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.type.FailureKind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.threeten.extra.MutableClock;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HealthTest {
	private static final ModelReference OPUS = ModelReference.parse("claude/claude-opus-5-5");
	private static final ModelReference HAIKU = ModelReference.parse("claude/claude-haiku-5-5");

	private MutableClock clock;
	private Health health;

	@BeforeEach
	void setUp() {
		clock = MutableClock.of(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);
		health = new Health(HealthSettings.defaults(), clock);
	}

	@Test
	void aRateLimit_WaitsAsLongAsTheProviderAsked() {
		health.fail(OPUS, new Failure(FailureKind.RATE_LIMITED, "429", Duration.ofSeconds(10)));

		assertFalse(health.available(OPUS));
		assertTrue(health.available(HAIKU));
		clock.add(Duration.ofSeconds(11));
		assertTrue(health.available(OPUS));
	}

	@Test
	void aProviderThatIsDown_SkipsAllItsModelsUntilOneAnswersOrTheTimePassed() {
		health.fail(OPUS, Failure.of(FailureKind.DOWN, "503"));

		assertFalse(health.available(HAIKU));
		health.recover(HAIKU);
		assertTrue(health.available(OPUS));
	}

	@Test
	void aMissingModel_StaysSkipped() {
		health.fail(OPUS, Failure.of(FailureKind.MISSING_MODEL, "404"));
		clock.add(Duration.ofDays(365));

		assertFalse(health.available(OPUS));
		assertTrue(health.available(HAIKU));
	}
}
