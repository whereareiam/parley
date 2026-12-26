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
import me.whereareiam.parley.model.answer.Finish;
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
import me.whereareiam.parley.testing.ScriptedProtocol;
import me.whereareiam.parley.type.ContentKind;
import me.whereareiam.parley.type.Ending;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.threeten.extra.MutableClock;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChatAgentTest {
	private static final ScriptedProtocol PROTOCOL = new ScriptedProtocol();
	private static final ModelReference MODEL = ModelReference.parse("claude/claude-opus-5-5");
	private static final ChatScope GENERAL = ChatScope.channel("general");
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Speaker BOB = new Speaker("2", "Bob");
	private static final Speaker YUI = new Speaker("Yui", "Yui");
	private static final Instant NOON = Instant.parse("2026-12-13T12:00:00Z");

	private ScriptedModel model;
	private MemoryTranscript transcript;
	private ProviderChain chain;
	private MutableClock clock;

	@BeforeEach
	void setUp() {
		clock = MutableClock.of(NOON, ZoneOffset.UTC);
		model = new ScriptedModel();
		transcript = new MemoryTranscript();
		Health health = new Health(HealthSettings.defaults(), Clock.systemUTC());
		chain = new ProviderChain("chat", List.of(new ProviderChain.Link(MODEL, model, List.of(), PROTOCOL, 0)), health);
	}

	@Test
	void aFinishedAnswer_EndsAnsweredWithItsText() {
		model.says("Hello Ann");

		Reply reply = agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		assertEquals(new Finish(Ending.ANSWERED, Set.of(ContentKind.TEXT)), reply.getFinish());
	}

	@Test
	void anAnswerCutOff_SaysSo_WithWhatItWrote() {
		model.cutOff("The first half of");

		Reply reply = agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		assertEquals("The first half of", reply.getText());
		assertEquals(new Finish(Ending.CUT_OFF, Set.of(ContentKind.TEXT)), reply.getFinish());
	}

	@Test
	void aRefusal_SaysSo_WithoutText() {
		model.refuses();

		Reply reply = agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		assertEquals("", reply.getText());
		assertEquals(new Finish(Ending.REFUSED, Set.of()), reply.getFinish());
	}

	@Test
	void anAnswerOfOnlyThinking_IsAskedOnceToWriteItsAnswer() {
		model.thinks("She greets me; I should greet back.").says("Hi Ann!");

		Reply reply = agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		assertEquals("Hi Ann!", reply.getText());
		assertEquals(2, model.requests().size());
		assertEquals(UserMessage.from(ChatAgent.FINISH), model.requests().getLast().messages().getLast());
	}

	@Test
	void anAnswerOfOnlyThinkingTwice_EndsWithoutText_AndSaysWhy() {
		model.thinks("Hm.").thinks("Hm again.");

		Reply reply = agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		assertEquals("", reply.getText());
		assertEquals(new Finish(Ending.ANSWERED, Set.of(ContentKind.THINKING)), reply.getFinish());
		assertEquals(2, model.requests().size());
	}

	@Test
	void aMessage_IsAnsweredWithTheScopesHistoryAndEachSpeakerNamed() {
		transcript.record(GENERAL, Utterance.agent(YUI, "Morning!", NOON));
		transcript.record(GENERAL, Utterance.member(BOB, "hi all", NOON));
		transcript.record(GENERAL, Utterance.agent(YUI, "Hi Bob", NOON));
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
	void theModel_IsToldWhoseMessageItAnswersAndThatTheOthersAreOnlyTheChatSoFar() {
		transcript.record(GENERAL, Utterance.member(BOB, "my cat is ill", NOON));
		model.says("56");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "what is 7 times 8?"));

		String told = model.requests().getFirst().messages().getFirst().toString();
		assertTrue(told.contains("The message you answer is the last one, by Ann."), told);
	}

	@Test
	void whatPeopleWroteSinceTheAgentLastSpoke_IsMarkedApartFromTheMessageAnswered() {
		transcript.record(GENERAL, Utterance.member(BOB, "morning", NOON));
		transcript.record(GENERAL, Utterance.agent(YUI, "Hi Bob", NOON));
		transcript.record(GENERAL, Utterance.member(BOB, "yo", NOON));
		model.says("Hello Ann");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "Yui"));

		List<ChatMessage> expected = List.of(UserMessage.from("Bob: morning"), AiMessage.from("Hi Bob"), earlier("Bob: yo"),
				UserMessage.from("Ann: Yui"));
		assertEquals(expected, model.requests().getFirst().messages().subList(1, 5));
	}

	@Test
	void whatTheWriterWroteRightBefore_IsReadAsOneMessageWithTheOneAnswered() {
		transcript.record(GENERAL, Utterance.member(BOB, "please fix it", NOON.minusSeconds(120)));
		transcript.record(GENERAL, Utterance.member(ANN, "looking", NOON.minusSeconds(100)));
		transcript.record(GENERAL, Utterance.member(ANN, "fixed", NOON.minusSeconds(50)));
		model.says("Yes, well done!");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "right, Yui?"));

		List<ChatMessage> expected = List.of(earlier("Bob: please fix it"), UserMessage.from("Ann: looking\nfixed\nright, Yui?"));
		assertEquals(expected, sent());
	}

	@Test
	void whatTheWriterWroteLongerBefore_StaysTheChatSoFar() {
		transcript.record(GENERAL, Utterance.member(ANN, "good night Bob", NOON.minusSeconds(61)));
		model.says("Heads!");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "Yui, flip a coin"));

		assertEquals(List.of(earlier("Ann: good night Bob"), UserMessage.from("Ann: Yui, flip a coin")), sent());
	}

	@Test
	void whatTheWriterWroteBeforeSomebodyElse_StaysTheChatSoFar() {
		transcript.record(GENERAL, Utterance.member(ANN, "fixed", NOON));
		transcript.record(GENERAL, Utterance.member(BOB, "yo", NOON));
		model.says("Hi!");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "Yui"));

		assertEquals(List.of(earlier("Ann: fixed"), earlier("Bob: yo"), UserMessage.from("Ann: Yui")), sent());
	}

	@Test
	void whatTheAgentAlreadyAnswered_IsNotReadAgainWithTheNextMessage() {
		transcript.record(GENERAL, Utterance.member(ANN, "fixed", NOON));
		transcript.record(GENERAL, Utterance.agent(YUI, "Well done!", NOON));
		model.says("Yes!");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "right?"));

		assertEquals(List.of(UserMessage.from("Ann: fixed"), AiMessage.from("Well done!"), UserMessage.from("Ann: right?")), sent());
	}

	@Test
	void theAnswer_IsRecordedInTheTranscriptAfterTheMessage() {
		model.says("Hello");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		List<Utterance> recorded = transcript.recent(new Exchange("m2", GENERAL, ANN, "later"), 10);

		assertEquals(List.of(Utterance.member(ANN, "hi", NOON), Utterance.agent(YUI, "Hello", NOON)), recorded);
	}

	@Test
	void theAnswer_IsRecordedWhenItWasWritten() {
		model.says("Hello");
		AgentFeature slow = exchange -> {
			clock.add(Duration.ofSeconds(40));
			return new Contribution(List.of(), List.of());
		};

		agent(List.of(slow), 6).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		List<Utterance> recorded = transcript.recent(new Exchange("m2", GENERAL, ANN, "later"), 10);
		assertEquals(List.of(NOON, NOON.plusSeconds(40)), recorded.stream().map(Utterance::getAt).toList());
	}

	@Test
	void theTokensAFeatureTook_CountTowardsTheAnswers() {
		model.says("Hello", 100, 10).says("Hello", 100, 10);
		Usage judged = Usage.builder().input(1_000).output(1).build();
		AgentFeature judging = exchange -> new Contribution(List.of(), List.of(), judged);
		Exchange exchange = new Exchange("m1", GENERAL, ANN, "hi");

		Usage plain = agent(List.of(), 6).respond(exchange).getUsage();
		Usage both = agent(List.of(judging), 6).respond(exchange).getUsage();

		assertEquals(plain.plus(judged), both);
	}

	@Test
	void aHistoryAge_LeavesOutOlderMessagesAndKeepsTheOneAnswered() {
		transcript.record(GENERAL, Utterance.member(BOB, "who won the event?", NOON.minus(Duration.ofHours(3))));
		transcript.record(GENERAL, Utterance.agent(YUI, "Carl did", NOON.minus(Duration.ofHours(3))));
		transcript.record(GENERAL, Utterance.member(BOB, "morning all", NOON.minus(Duration.ofMinutes(15))));
		transcript.record(GENERAL, Utterance.member(BOB, "back", NOON.minus(Duration.ofMinutes(2))));
		model.says("Hi Ann");

		agent(settings().historyAge(Duration.ofMinutes(15)).build()).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		List<ChatMessage> expected = List.of(earlier("Bob: morning all"), earlier("Bob: back"), UserMessage.from("Ann: hi"));
		assertEquals(expected, model.requests().getFirst().messages().subList(1, 4));
	}

	@Test
	void aHistoryAge_StillSeesAtMostTheHistoryLimit() {
		transcript.record(GENERAL, Utterance.member(BOB, "one", NOON.minus(Duration.ofMinutes(3))));
		transcript.record(GENERAL, Utterance.member(BOB, "two", NOON.minus(Duration.ofMinutes(2))));
		transcript.record(GENERAL, Utterance.member(BOB, "three", NOON.minus(Duration.ofMinutes(1))));
		model.says("Hi");

		agent(settings().historyLimit(2).historyAge(Duration.ofHours(1)).build()).respond(new Exchange("m1", GENERAL, ANN, "hi"));

		List<ChatMessage> expected = List.of(earlier("Bob: two"), earlier("Bob: three"), UserMessage.from("Ann: hi"));
		assertEquals(expected, model.requests().getFirst().messages().subList(1, 4));
	}

	@Test
	void aQuietScope_IsAnsweredFromTheMessageAlone() {
		transcript.record(GENERAL, Utterance.member(BOB, "who won the event?", NOON.minus(Duration.ofHours(3))));
		model.says("Hello Ann");

		agent(settings().historyAge(Duration.ofMinutes(15)).build()).respond(new Exchange("m1", GENERAL, ANN, "hello"));

		List<ChatMessage> messages = model.requests().getFirst().messages();
		assertEquals(2, messages.size());
		assertEquals(UserMessage.from("Ann: hello"), messages.getLast());
	}

	@Test
	void withoutAHistoryAge_TheHistoryIsReadWhateverItsAge() {
		transcript.record(GENERAL, Utterance.member(BOB, "who won the event?", NOON.minus(Duration.ofDays(2))));
		model.says("Hello Ann");

		agent(List.of(), 6).respond(new Exchange("m1", GENERAL, ANN, "hello"));

		assertEquals(earlier("Bob: who won the event?"), model.requests().getFirst().messages().get(1));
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

		AgentFeature tools = exchange -> new Contribution(List.of(), List.of(lookup));

		Reply reply = new ChatAgent(settings, chain, transcript, List.of(tools), clock).respond(new Exchange("m1", GENERAL, ANN, "?"));

		assertEquals(400, model.requests().getFirst().maxOutputTokens());
		assertEquals(Usage.builder().input(120).output(15).build(), reply.getUsage());
	}

	@Test
	void attachedFiles_AreReadAfterTheMessage() {
		model.says("The log shows a missing mod");
		Exchange exchange = new Exchange("m1", GENERAL, ANN, "it crashes", List.of(new Attachment("latest.log", "Missing mod: sodium")));

		agent(List.of(), 6).respond(exchange);

		assertEquals(UserMessage.from("Ann: it crashes\n\n[Attached file latest.log]\nMissing mod: sodium"),
				model.requests().getFirst().messages().getLast());
	}

	// What the model read after its instructions.
	private List<ChatMessage> sent() {
		List<ChatMessage> messages = model.requests().getFirst().messages();

		return messages.subList(1, messages.size());
	}

	private static UserMessage earlier(String line) {
		return UserMessage.from(Conversation.EARLIER + line);
	}

	private ChatAgent agent(List<AgentFeature> features, int toolRounds) {
		return new ChatAgent(settings().toolRounds(toolRounds).build(), chain, transcript, features, clock);
	}

	private ChatAgent agent(AgentSettings settings) {
		return new ChatAgent(settings, chain, transcript, List.of(), clock);
	}

	private static AgentSettings.AgentSettingsBuilder settings() {
		return AgentSettings.builder().name("Yui").chain("chat").instructions("You are Yui.");
	}
}
