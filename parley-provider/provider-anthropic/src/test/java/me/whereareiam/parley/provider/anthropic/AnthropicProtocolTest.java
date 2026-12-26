package me.whereareiam.parley.provider.anthropic;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpServer;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.http.client.SuccessfulHttpResponse;
import dev.langchain4j.model.anthropic.AnthropicChatModel;
import dev.langchain4j.model.anthropic.AnthropicChatResponseMetadata;
import dev.langchain4j.model.anthropic.AnthropicTokenUsage;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.FinishReason;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.type.ContentKind;
import me.whereareiam.parley.type.Effort;
import me.whereareiam.parley.type.Ending;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnthropicProtocolTest {
	private static final String THOUGHT = "{\"type\":\"thinking\",\"thinking\":\"\",\"signature\":\"c2ln\"}";
	private static final String TEXT = "{\"type\":\"text\",\"text\":\"hi\"}";

	private static ChatResponse answered(String stopReason, FinishReason finish) {
		SuccessfulHttpResponse raw = SuccessfulHttpResponse.builder().statusCode(200)
				.body("{\"type\":\"message\",\"stop_reason\":\"" + stopReason + "\"}").build();

		return ChatResponse.builder()
				.aiMessage(AiMessage.from("x"))
				.metadata(AnthropicChatResponseMetadata.builder().rawHttpResponse(raw).finishReason(finish).build())
				.build();
	}

	private final AnthropicProtocol provider = new AnthropicProtocol();
	private HttpServer api;
	private String answer = TEXT;
	private JsonNode sent;

	@BeforeEach
	void startTheApi() throws IOException {
		api = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		api.createContext("/", exchange -> {
			sent = new ObjectMapper().readTree(exchange.getRequestBody());
			byte[] body = ("{\"id\":\"m\",\"type\":\"message\",\"role\":\"assistant\",\"model\":\"x\",\"content\":[" + answer
					+ "],\"stop_reason\":\"end_turn\",\"usage\":{\"input_tokens\":1,\"output_tokens\":1}}")
					.getBytes(StandardCharsets.UTF_8);
			exchange.getResponseHeaders().add("Content-Type", "application/json");
			exchange.sendResponseHeaders(200, body.length);
			exchange.getResponseBody().write(body);
			exchange.close();
		});
		api.start();
	}

	@AfterEach
	void stopTheApi() {
		api.stop(0);
	}

	@Test
	void aModel_IsBuiltForTheProvidersAddressAndKey() {
		ProviderSettings settings = ProviderSettings.builder()
				.name("main")
				.protocol(provider.name())
				.url("https://example.test/v1")
				.key("test-key")
				.build();

		assertInstanceOf(AnthropicChatModel.class, provider.model(settings, "some-model", Thinking.modelDefault()));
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
	void theMarkers_AreWrittenInLowerCase() {
		assertTrue(provider.balanceMarkers().stream().allMatch(marker -> marker.equals(marker.toLowerCase())));
		assertEquals("anthropic", provider.name());
	}

	@Test
	void theModelsDefault_NamesNoThinkingAndNoEffort() {
		ask(Thinking.modelDefault());

		assertFalse(sent.has("thinking"), sent.toString());
		assertFalse(sent.has("output_config"), sent.toString());
		assertEquals(1000 + Thinking.DEFAULT_ROOM, sent.path("max_tokens").asInt());
	}

	@Test
	void off_DisablesThinkingAndLeavesTheAnswersMost() {
		ask(Thinking.off());

		assertEquals("disabled", sent.path("thinking").path("type").asText());
		assertFalse(sent.has("output_config"), sent.toString());
		assertEquals(1000, sent.path("max_tokens").asInt());
	}

	@ParameterizedTest
	@EnumSource(names = {"LOW", "MEDIUM", "HIGH", "XHIGH", "MAX"})
	void anEffort_IsSentWithAdaptiveThinkingAndItsRoom(Effort effort) {
		ask(Thinking.of(effort, 500));

		assertEquals("adaptive", sent.path("thinking").path("type").asText());
		assertFalse(sent.path("thinking").has("budget_tokens"), sent.toString());
		assertEquals(effort.getWord(), sent.path("output_config").path("effort").asText());
		assertEquals(1500, sent.path("max_tokens").asInt());
	}

	@Test
	void thinkingWithoutItsText_StillCountsAsThinking() {
		answer = THOUGHT;
		assertEquals(Set.of(ContentKind.THINKING), provider.content(ask(Thinking.modelDefault())));

		answer = THOUGHT + "," + TEXT;
		assertEquals(Set.of(ContentKind.THINKING, ContentKind.TEXT), provider.content(ask(Thinking.modelDefault())));

		answer = TEXT;
		assertEquals(Set.of(ContentKind.TEXT), provider.content(ask(Thinking.modelDefault())));
	}

	private ChatResponse ask(Thinking thinking) {
		ProviderSettings settings = ProviderSettings.builder()
				.name("main")
				.protocol(provider.name())
				.url("http://localhost:" + api.getAddress().getPort() + "/v1")
				.key("test-key")
				.maxTokens(1000)
				.build();

		return provider.model(settings, "some-model", thinking).chat(UserMessage.from("Ann: hi"));
	}
}
