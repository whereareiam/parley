package me.whereareiam.parley.provider.openai;

import dev.langchain4j.model.openai.OpenAiChatModel;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OpenAiProtocolTest {
	private final OpenAiProtocol provider = new OpenAiProtocol();

	@Test
	void aModel_IsBuiltForTheProvidersAddressAndKey() {
		ProviderSettings settings = ProviderSettings.builder()
				.name("main")
				.protocol(provider.name())
				.url("https://example.test/v1")
				.key("test-key")
				.build();

		assertInstanceOf(OpenAiChatModel.class, provider.model(settings, "some-model"));
	}

	@Test
	void theMarkers_AreWrittenInLowerCase() {
		assertTrue(provider.balanceMarkers().stream().allMatch(marker -> marker.equals(marker.toLowerCase())));
		assertEquals("openai", provider.name());
	}
}
