package me.whereareiam.parley.provider.anthropic;

import dev.langchain4j.model.anthropic.AnthropicChatModel;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnthropicProtocolTest {
	private final AnthropicProtocol provider = new AnthropicProtocol();

	@Test
	void aModel_IsBuiltForTheProvidersAddressAndKey() {
		ProviderSettings settings = ProviderSettings.builder()
				.name("main")
				.protocol(provider.name())
				.url("https://example.test/v1")
				.key("test-key")
				.build();

		assertInstanceOf(AnthropicChatModel.class, provider.model(settings, "some-model"));
	}

	@Test
	void theMarkers_AreWrittenInLowerCase() {
		assertTrue(provider.balanceMarkers().stream().allMatch(marker -> marker.equals(marker.toLowerCase())));
		assertEquals("anthropic", provider.name());
	}
}
