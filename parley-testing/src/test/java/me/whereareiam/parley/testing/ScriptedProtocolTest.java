package me.whereareiam.parley.testing;

import me.whereareiam.parley.model.provider.ProviderSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

class ScriptedProtocolTest {
	@Test
	void aProvidersModel_IsTheScriptedModelTheTestSetUp() {
		ScriptedProtocol provider = new ScriptedProtocol();
		ScriptedModel opus = provider.model("claude", "opus");

		assertSame(opus, provider.model(ProviderSettings.builder().name("claude").protocol("scripted").key("k").build(), "opus"));
	}
}
