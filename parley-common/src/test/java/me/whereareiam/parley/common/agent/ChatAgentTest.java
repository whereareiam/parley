package me.whereareiam.parley.common.agent;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ToolChoice;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.common.chain.Health;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.answer.Reply;
import me.whereareiam.parley.model.answer.ToolUse;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.Attachment;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.testing.MemoryTranscript;
import me.whereareiam.parley.testing.ScriptedModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatAgentTest {
	private static final ModelReference MODEL = ModelReference.parse("claude/claude-opus-5-5");
	private static final ChatScope GENERAL = ChatScope.channel("general");
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Speaker BOB = new Speaker("2", "Bob");
	private static final Speaker YUI = new Speaker("Yui", "Yui");

	private ScriptedModel model;
	private MemoryTranscript transcript;
	private ProviderChain chain;

	@BeforeEach
	void setUp() {
		model = new ScriptedModel();
		transcript = new MemoryTranscript();
		Health health = new Health(HealthSettings.defaults(), Clock.systemUTC());
		chain = new ProviderChain("chat", List.of(new ProviderChain.Link(MODEL, model, List.of())), health);
	}

	@Test
	void aMessage_IsAnsweredWithTheScopesHistoryAndEachSpeakerNamed() {
		transcript.record(GENERAL, Utterance.agent(YUI, "Morning!"));
		transcript.record(GENERAL, Utterance.member(BOB, "hi all"));
		transcript.record(GENERAL, Utterance.agent(YUI, "Hi Bob"));
		model.says("Hello Ann");

		Reply reply = agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "what's up?"));

		List<ChatMessage> messages = model.requests().getFirst().messages();
		assertEquals("Hello Ann", reply.getText());
		assertEquals(MODEL, reply.getModel());
		assertInstanceOf(SystemMessage.class, messages.getFirst());
		List<ChatMessage> expected = List.of(UserMessage.from("Bob: hi all"), AiMessage.from("Hi Bob"),
				UserMessage.from("Ann: what's up?"));
		assertEquals(expected, messages.subList(1, 4));
	}

	@Test
	void theAnswer_IsRecordedInTheTranscriptAfterTheMessage() {
		model.says("Hello");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		List<Utterance> recorded = transcript.recent(new Exchange("m2", GENERAL, ANN, "later"), 10);

		assertEquals(List.of(Utterance.member(ANN, "hi"), Utterance.agent(YUI, "Hello")), recorded);
	}

	@Test
	void theFeatures_AddTheirInstructionsAndTheToolsTheModelCalls() {
		List<String> calls = new ArrayList<>();
		Tool lookup = Tool.named("lookup").describedAs("Looks up").text("q", "What to look up").action(arguments -> {
			calls.add(arguments.text("q"));
			return "found it";
		});
		model.calls("lookup", "{\"q\":\"roles\"}").says("Roles are picked with /topics");

		Reply reply = agent(List.of(exchange -> new Contribution(List.of("Be brief."), List.of(lookup))), 6)
				.respond(new Exchange("m1", GENERAL, ANN, "how do roles work?"));

		assertEquals("Roles are picked with /topics", reply.getText());
		assertEquals(List.of("roles"), calls);
		assertEquals(List.of(new ToolUse("lookup", "{\"q\":\"roles\"}", "found it")), reply.getTools());
		ChatRequest second = model.requests().get(1);
		assertInstanceOf(ToolExecutionResultMessage.class, second.messages().getLast());
		assertTrue(((SystemMessage) second.messages().getFirst()).text().endsWith("Be brief."));
	}

	@Test
	void theLastRoundOfTools_OffersNoneSoTheModelAnswers() {
		Tool lookup = Tool.named("lookup").action(arguments -> "nothing");
		model.calls("lookup", "{}").says("I could not find it");

		Reply reply = agent(List.of(exchange -> new Contribution(List.of(), List.of(lookup))), 1)
				.respond(new Exchange("m1", GENERAL, ANN, "?"));

		assertEquals("I could not find it", reply.getText());
		assertEquals(ToolChoice.AUTO, model.requests().get(0).toolChoice());
		assertEquals(ToolChoice.NONE, model.requests().get(1).toolChoice());
	}

	@Test
	void aMistakeInTheArguments_IsAnsweredToTheModel() {
		Tool lookup = Tool.named("lookup").text("q", "What to look up").action(arguments -> arguments.text("q"));
		model.calls("lookup", "{\"q\":5}").says("Sorry");

		Reply reply = agent(List.of(exchange -> new Contribution(List.of(), List.of(lookup))), 6)
				.respond(new Exchange("m1", GENERAL, ANN, "?"));

		assertEquals("q must be a text.", reply.getTools().getFirst().getResult());
		assertEquals("q must be a text.", ((ToolExecutionResultMessage) model.requests().get(1).messages().getLast()).text());
	}

	@Test
	void anAgentsReplyCap_IsAskedOfTheModelAndTheTokensAreCounted() {
		model.calls("lookup", "{\"q\":\"x\"}").says("Short", 120, 15);
		Tool lookup = Tool.named("lookup").text("q", "What").action(arguments -> "found");
		AgentSettings settings = AgentSettings.builder().name("Yui").chain("chat").instructions("").maxReply(400).build();

		Reply reply = new ChatAgent(settings, chain, transcript, List.of(exchange -> new Contribution(List.of(), List.of(lookup))))
				.respond(new Exchange("m1", GENERAL, ANN, "?"));

		assertEquals(400, model.requests().getFirst().maxOutputTokens());
		assertEquals(new Usage(120, 15), reply.getUsage());
	}

	@Test
	void attachedFiles_AreReadAfterTheMessage() {
		model.says("The log shows a missing mod");
		Exchange exchange = new Exchange("m1", GENERAL, ANN, "it crashes", List.of(new Attachment("latest.log", "Missing mod: sodium")));

		agent(List.of(), 6).respond(exchange);

		assertEquals(UserMessage.from("Ann: it crashes\n\n[Attached file latest.log]\nMissing mod: sodium"),
				model.requests().getFirst().messages().getLast());
	}

	private ChatAgent agent(List<AgentFeature> features, int toolRounds) {
		AgentSettings settings = AgentSettings.builder()
				.name("Yui")
				.chain("chat")
				.instructions("You are Yui.")
				.toolRounds(toolRounds)
				.build();
		return new ChatAgent(settings, chain, transcript, features);
	}
}
