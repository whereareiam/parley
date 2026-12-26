package me.whereareiam.parley.provider.openai;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiTokenUsage;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

		assertInstanceOf(OpenAiChatModel.class, provider.model(settings, "some-model", Thinking.modelDefault()));
	}

	@Test
	void aThinkingItCannotSet_IsRefusedByTheModelsName() {
		ProviderSettings settings = ProviderSettings.builder().name("main").protocol(provider.name()).key("k").build();

		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
				() -> provider.model(settings, "some-model", Thinking.off()));

		assertTrue(refused.getMessage().contains("'main/some-model'"), refused.getMessage());
	}

	@Test
	void whatTheCacheServed_IsTakenOutOfThePromptTokens() {
		OpenAiTokenUsage tokens = OpenAiTokenUsage.builder()
				.inputTokenCount(2006)
				.inputTokensDetails(OpenAiTokenUsage.InputTokensDetails.builder().cachedTokens(1920).build())
				.outputTokenCount(300)
				.build();
		ChatResponse response = ChatResponse.builder().aiMessage(AiMessage.from("hi")).tokenUsage(tokens).build();

		Usage usage = provider.usage(response);

		assertEquals(Usage.builder().input(86).cacheRead(1920).output(300).build(), usage);
		assertEquals(2306, usage.total());
	}

	@Test
	void aResellerWithoutCacheCounts_HasOnlyReadAndWrittenTokens() {
		OpenAiTokenUsage tokens = OpenAiTokenUsage.builder().inputTokenCount(100).outputTokenCount(20).build();
		ChatResponse response = ChatResponse.builder().aiMessage(AiMessage.from("hi")).tokenUsage(tokens).build();

		assertEquals(Usage.builder().input(100).output(20).build(), provider.usage(response));
	}

	@Test
	void theMarkers_AreWrittenInLowerCase() {
		assertTrue(provider.balanceMarkers().stream().allMatch(marker -> marker.equals(marker.toLowerCase())));
		assertEquals("openai", provider.name());
	}
}
