package me.whereareiam.parley.common.chain;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import me.whereareiam.parley.exception.ChainExhaustedException;
import me.whereareiam.parley.exception.RefusedRequestException;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.testing.ScriptedModel;
import me.whereareiam.parley.testing.ScriptedProtocol;
import me.whereareiam.parley.type.Ending;
import me.whereareiam.parley.type.FailureKind;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.threeten.extra.MutableClock;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProviderChainTest {
	private static final ScriptedProtocol PROTOCOL = new ScriptedProtocol();
	private static final ModelReference OPUS = ModelReference.parse("claude/claude-opus-5-5");
	private static final ModelReference HAIKU = ModelReference.parse("claude/claude-haiku-5-5");
	private static final ModelReference GLM = ModelReference.parse("willow/glm-5.4");
	private static final ChatRequest REQUEST = ChatRequest.builder().messages(UserMessage.from("Ann: hi")).build();

	private MutableClock clock;
	private ScriptedModel opus;
	private ScriptedModel haiku;
	private ScriptedModel glm;
	private ProviderChain chain;

	@BeforeEach
	void setUp() {
		clock = MutableClock.of(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);
		opus = new ScriptedModel();
		haiku = new ScriptedModel();
		glm = new ScriptedModel();
		Health health = new Health(HealthSettings.defaults(), clock);
		chain = new ProviderChain("smart", List.of(
				new ProviderChain.Link(OPUS, opus, List.of("credit balance"), PROTOCOL::ending, 0),
				new ProviderChain.Link(HAIKU, haiku, List.of("credit balance"), PROTOCOL::ending, 0),
				new ProviderChain.Link(GLM, glm, List.of("insufficient_quota"), PROTOCOL::ending, 0)
		), health);
	}

	@Test
	void theFirstModel_AnswersWhileItWorks() {
		opus.says("hello");

		ProviderChain.Answer answer = chain.answer(REQUEST);

		assertEquals("hello", answer.getResponse().aiMessage().text());
		assertEquals(OPUS, answer.getModel());
	}

	@Test
	void aModelThatThinks_GetsRoomForItsThinkingOnTopOfTheAnswersMost() {
		ScriptedModel thinker = new ScriptedModel().says("hi");
		ProviderChain.Link link = new ProviderChain.Link(OPUS, thinker, List.of(), PROTOCOL::ending, 1024);
		ProviderChain thinking = new ProviderChain("smart", List.of(link),
				new Health(HealthSettings.defaults(), clock));
		ChatRequest limited = REQUEST.toBuilder().maxOutputTokens(400).build();

		ProviderChain.Answer answer = thinking.answer(limited);

		assertEquals(1424, thinker.requests().getFirst().maxOutputTokens());
		assertEquals(Ending.ANSWERED, answer.getEnding());
	}

	@Test
	void aProviderOutOfBalance_IsSkippedWithAllItsModelsForHalfAnHour() {
		opus.fails(400, "{\"error\":{\"message\":\"Your credit balance is too low\"}}");
		glm.says("first").says("second").says("third");

		assertEquals(GLM, chain.answer(REQUEST).getModel());
		assertEquals(GLM, chain.answer(REQUEST).getModel());
		clock.add(Duration.ofMinutes(31));
		opus.says("back");

		assertEquals(OPUS, chain.answer(REQUEST).getModel());
		assertEquals(0, haiku.requests().size());
	}

	@Test
	void aRateLimitedModel_IsSkippedAloneForAMinute() {
		opus.fails(429, "rate_limit_error");
		haiku.says("instead");

		assertEquals(HAIKU, chain.answer(REQUEST).getModel());
		clock.add(Duration.ofSeconds(61));
		opus.says("again");

		assertEquals(OPUS, chain.answer(REQUEST).getModel());
	}

	@Test
	void aRefusedKey_IsSkippedUntilTheChainIsBuiltAgain() {
		opus.fails(401, "invalid x-api-key");
		glm.says("one").says("two");

		chain.answer(REQUEST);
		clock.add(Duration.ofDays(30));

		assertEquals(GLM, chain.answer(REQUEST).getModel());
		assertEquals(1, opus.requests().size());
	}

	@Test
	void aMalformedRequest_AsksNoOtherModel() {
		opus.fails(400, "messages: roles must alternate");

		RefusedRequestException refused = assertThrows(RefusedRequestException.class, () -> chain.answer(REQUEST));

		assertEquals(OPUS, refused.getModel());
		assertEquals(0, haiku.requests().size());
	}

	@Test
	void aChainWhoseModelsAllFail_SaysWhyEachFailedAndWhichWereSkipped() {
		opus.fails(503, "overloaded");
		glm.fails(429, "{\"error\":{\"code\":\"insufficient_quota\"}}");

		ChainExhaustedException exhausted = assertThrows(ChainExhaustedException.class, () -> chain.answer(REQUEST));

		assertEquals(List.of(OPUS, GLM), List.copyOf(exhausted.getFailures().keySet()));
		assertEquals(FailureKind.OUT_OF_BALANCE, exhausted.getFailures().get(GLM).getKind());
		assertEquals(List.of(HAIKU), exhausted.getSkipped());
	}
}
