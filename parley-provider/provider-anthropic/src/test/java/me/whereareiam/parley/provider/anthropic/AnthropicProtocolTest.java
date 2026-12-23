package me.whereareiam.parley.provider.anthropic;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.http.client.SuccessfulHttpResponse;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.anthropic.AnthropicChatResponseMetadata;
import dev.langchain4j.model.anthropic.AnthropicTokenUsage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.FinishReason;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.type.Ending;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnthropicProtocolTest {
	private static ChatResponse answered(String stopReason, FinishReason finish) {
		SuccessfulHttpResponse raw = SuccessfulHttpResponse.builder().statusCode(200)
				.body("{\"type\":\"message\",\"stop_reason\":\"" + stopReason + "\"}").build();

		return ChatResponse.builder()
				.aiMessage(AiMessage.from("x"))
				.metadata(AnthropicChatResponseMetadata.builder().rawHttpResponse(raw).finishReason(finish).build())
				.build();
	}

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
	void theApisStopReason_SaysWhyTheModelStopped() {
		assertEquals(Ending.REFUSED, provider.ending(answered("refusal", FinishReason.OTHER)));
		assertEquals(Ending.CUT_OFF, provider.ending(answered("max_tokens", FinishReason.LENGTH)));
		assertEquals(Ending.ANSWERED, provider.ending(answered("end_turn", FinishReason.STOP)));
		assertEquals(Ending.OTHER, provider.ending(answered("pause_turn", FinishReason.OTHER)));
	}

	@Test
	void withoutTheApisResponse_TheFinishReasonSaysIt() {
		ChatResponse response = ChatResponse.builder().aiMessage(AiMessage.from("hi")).finishReason(FinishReason.LENGTH).build();

		assertEquals(Ending.CUT_OFF, provider.ending(response));
	}

	@Test
	void whatTheCacheServedAndKept_IsCountedBesideTheInput() {
		AnthropicTokenUsage tokens = AnthropicTokenUsage.builder()
				.inputTokenCount(100)
				.cacheReadInputTokens(9000)
				.cacheCreationInputTokens(2000)
				.outputTokenCount(20)
				.build();
		ChatResponse response = ChatResponse.builder().aiMessage(AiMessage.from("hi")).tokenUsage(tokens).build();

		assertEquals(Usage.builder().input(100).cacheRead(9000).cacheWritten(2000).output(20).build(), provider.usage(response));
	}

	@Test
	void theThinkingAllowed_IsReservedOnTopOfTheAnswer() {
		ProviderSettings thinking = ProviderSettings.builder().name("main").protocol(provider.name()).key("k").thinking(1024).build();
		ProviderSettings none = ProviderSettings.builder().name("main").protocol(provider.name()).key("k").build();

		assertEquals(1024, provider.reserved(thinking));
		assertEquals(0, provider.reserved(none));
		assertInstanceOf(AnthropicChatModel.class, provider.model(thinking, "some-model"));
	}

	@Test
	void theMarkers_AreWrittenInLowerCase() {
		assertTrue(provider.balanceMarkers().stream().allMatch(marker -> marker.equals(marker.toLowerCase())));
		assertEquals("anthropic", provider.name());
	}
}
