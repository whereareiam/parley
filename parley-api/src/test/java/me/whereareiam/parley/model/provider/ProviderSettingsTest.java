package me.whereareiam.parley.model.provider;

import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class ProviderSettingsTest {
	@Test
	void theSettingsText_LeavesTheKeyOut() {
		ProviderSettings settings = ProviderSettings.builder().name("claude").protocol("anthropic").key("sk-secret").build();

		assertFalse(settings.toString().contains("sk-secret"));
	}

	@Test
	void settingsLeftOut_TakeTheirDefaults() {
		ProviderSettings settings = ProviderSettings.builder().name("claude").protocol("anthropic").key("k").build();

		assertEquals(Duration.ofMinutes(2), settings.getTimeout());
		assertEquals(4096, settings.getMaxTokens());
	}
}
