package me.whereareiam.parley;

import com.sun.net.httpserver.HttpServer;
import dev.langchain4j.model.chat.request.ChatRequest;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.judge.JudgeProtocol;
import me.whereareiam.parley.judge.ListenJudge;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.judge.Category;
import me.whereareiam.parley.model.judge.ClassifierSettings;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.judge.JudgeSettings;
import me.whereareiam.parley.model.judge.Judgement;
import me.whereareiam.parley.model.judge.ListenSettings;
import me.whereareiam.parley.model.provider.ChainModel;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.provider.anthropic.AnthropicProtocol;
import me.whereareiam.parley.testing.MemoryTranscript;
import me.whereareiam.parley.testing.ScriptedProtocol;
import me.whereareiam.parley.type.Effort;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParleyTest {
	private static final ProviderSettings CLAUDE = ProviderSettings.builder().name("claude").protocol("scripted").key("key").build();
	private static final ProviderSettings WILLOW = ProviderSettings.builder().name("willow").protocol("scripted").key("key").build();
	private static final ProviderSettings JEV = ProviderSettings.builder().name("jev").protocol("judging").key("key").build();

	private static final ModelReference WILLOW_GLM = ModelReference.parse("willow/glm");
	private static final Category SPAM = new Category("spam", "advertising");
	private static final Exchange HEY = new Exchange("m1", ChatScope.channel("1"), new Speaker("2", "Ann"), "hey");

	// An answer of the Claude API whose prompt cache served and kept tokens, and what it counts.
	private static final String CACHED_ANSWER = """
			{"id":"msg_1","type":"message","role":"assistant","model":"claude","content":[{"type":"text","text":"Yes."}],
			"stop_reason":"end_turn","usage":{"input_tokens":100,"cache_creation_input_tokens":2000,
			"cache_read_input_tokens":9000,"output_tokens":20}}""";
	private static final Usage CACHED = Usage.builder().input(100).cacheRead(9000).cacheWritten(2000).output(20).build();

	private HttpServer claudeApi;

	private final ScriptedProtocol scripted = new ScriptedProtocol();

	// A protocol that only judges, and holds every message meant with a probability of 0.7.
	private final JudgeProtocol judging = new JudgeProtocol() {
		@Override
		public String name() {
			return "judging";
		}

		@Override
		public Judge judge(ProviderSettings provider, String model) {
			return (scene, question) -> new Estimate(0.7, Usage.builder().input(30).output(1).build());
		}
	};

	@AfterEach
	void stopTheApi() {
		if (claudeApi != null) claudeApi.stop(0);
	}

	@Test
	void anAnswersUsage_CountsWhatClaudesCacheServedAndKept() throws IOException {
		AgentSettings settings = AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui.").build();
		Agent agent = overTheClaudeApi().agent(settings, new MemoryTranscript(), List.of());

		assertEquals(CACHED, agent.respond(HEY).getUsage());
	}

	@Test
	void aJudgementsUsage_CountsWhatClaudesCacheServedAndKept() throws IOException {
		assertEquals(CACHED, listen(overTheClaudeApi(), "quick", 0.5).judge(HEY).getUsage());
	}

	@Test
	void anAgent_AsksTheModelsOfItsChainInOrder() {
		scripted.model("claude", "opus").fails(402, "payment required");
		scripted.model("willow", "glm").says("hi");
		Parley parley = parley(List.of(new ChainSettings("smart", 
				List.of(ChainModel.parse("claude/opus"), ChainModel.parse("willow/glm")))), List.of());

		AgentSettings settings = AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui.").build();
		Agent agent = parley.agent(settings, new MemoryTranscript(), List.of());

		assertEquals(WILLOW_GLM, agent.respond(HEY).getModel());
	}

	@Test
	void aModel_GetsRoomForItsThinkingOnlyInTheChainThatLetsItThink() {
		scripted.model("willow", "glm").says("hi").says("hi");
		Parley parley = parley(List.of(new ChainSettings("smart", List.of(ChainModel.parse("willow/glm", Thinking.of(Effort.LOW, 1024)))),
				new ChainSettings("cheap", List.of(ChainModel.parse("willow/glm", Thinking.off())))), List.of());

		for (String chain : List.of("smart", "cheap"))
			parley.agent(AgentSettings.builder().name("Yui").chain(chain).instructions("").maxReply(400).build(), new MemoryTranscript(),
					List.of()).respond(HEY);

		assertEquals(List.of(1424, 400), scripted.model("willow", "glm").requests().stream().map(ChatRequest::maxOutputTokens).toList());
	}

	@Test
	void aChainNamingAnUnknownProvider_StopsTheBuild() {
		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
				() -> parley(List.of(new ChainSettings("smart", List.of(ChainModel.parse("openai/gpt")))), List.of()));

		assertTrue(refused.getMessage().contains("'openai'"), refused.getMessage());
	}

	@Test
	void anAgentOfAnUnknownChain_IsRefused() {
		Parley parley = parley(List.of(new ChainSettings("smart", List.of(ChainModel.parse("claude/opus")))), List.of());
		AgentSettings settings = AgentSettings.builder().name("Yui").chain("cheap").instructions("").build();

		assertThrows(IllegalArgumentException.class, () -> parley.agent(settings, new MemoryTranscript(), List.of()));
	}

	@Test
	void aJudgingModel_JudgesWithItsProtocolAgainstTheThreshold() {
		Parley parley = parley(List.of(), List.of(JudgeSettings.model("jev", ModelReference.parse("jev/jev-latest"))));

		Judgement low = listen(parley, "jev", 0.5).judge(HEY);
		Judgement high = listen(parley, "jev", 0.8).judge(HEY);

		assertTrue(low.isMeant());
		assertFalse(high.isMeant());
		assertEquals(Usage.builder().input(30).output(1).build(), low.getUsage());
	}

	@Test
	void aJudgeOverAChain_AsksItsModelsForYesOrNo() {
		scripted.model("willow", "glm").says("No.");
		ChainSettings cheap = new ChainSettings("cheap", List.of(ChainModel.parse("willow/glm")));
		Parley parley = parley(List.of(cheap), List.of(JudgeSettings.chain("quick", "cheap")));

		assertFalse(listen(parley, "quick", 0.5).judge(HEY).isMeant());
	}

	@Test
	void aJudgeOfAProtocolThatDoesNotJudge_StopsTheBuild() {
		List<JudgeSettings> judges = List.of(JudgeSettings.model("jev", ModelReference.parse("claude/opus")));

		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> parley(List.of(), judges));

		assertTrue(refused.getMessage().contains("does not judge"), refused.getMessage());
	}

	@Test
	void aChainOfAProtocolWithoutChatModels_StopsTheBuild() {
		List<ChainSettings> chains = List.of(new ChainSettings("smart", List.of(ChainModel.parse("jev/jev-latest"))));

		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> parley(chains, List.of()));

		assertTrue(refused.getMessage().contains("has no chat models"), refused.getMessage());
	}

	@Test
	void aListenJudgeOfAnUnknownJudge_IsRefused() {
		Parley parley = parley(List.of(), List.of());

		assertThrows(IllegalArgumentException.class, () -> listen(parley, "jev", 0.5));
	}

	@Test
	void aClassifier_AsksTheModelsOfItsChain() {
		scripted.model("willow", "glm").says("Reason: It sells accounts.\nCategory: spam");
		Parley parley = parley(List.of(new ChainSettings("cheap", List.of(ChainModel.parse("willow/glm")))), List.of());

		assertEquals(SPAM, parley.classifier(classifying("cheap")).classify("cheap accounts here").getCategory());
	}

	@Test
	void aClassifierOfAnUnknownChain_IsRefused() {
		Parley parley = parley(List.of(), List.of());

		assertThrows(IllegalArgumentException.class, () -> parley.classifier(classifying("cheap")));
	}

	private static ClassifierSettings classifying(String chain) {
		return ClassifierSettings.builder().chain(chain).instructions("Posts of a forum.").category(SPAM).build();
	}

	// Parley over a server on this machine that answers as the Claude API does.
	private Parley overTheClaudeApi() throws IOException {
		claudeApi = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
		claudeApi.createContext("/", call -> {
			byte[] body = CACHED_ANSWER.getBytes(StandardCharsets.UTF_8);
			call.getRequestBody().readAllBytes();
			call.getResponseHeaders().add("Content-Type", "application/json");
			call.sendResponseHeaders(200, body.length);
			call.getResponseBody().write(body);
			call.close();
		});
		claudeApi.start();

		ProviderSettings claude = ProviderSettings.builder().name("claude").protocol("anthropic").key("test-key")
				.url("http://localhost:" + claudeApi.getAddress().getPort() + "/v1").build();
		ChainSettings smart = new ChainSettings("smart", List.of(ChainModel.parse("claude/opus")));
		List<JudgeSettings> judges = List.of(JudgeSettings.chain("quick", "smart"));

		return Parley.of(new ParleySettings(List.of(claude), List.of(smart), judges, HealthSettings.defaults()),
				List.of(new AnthropicProtocol()), Clock.systemUTC());
	}

	private static ListenJudge listen(Parley parley, String judge, double threshold) {
		ListenSettings settings = ListenSettings.builder().judge(judge).question("Is it meant for Yui?").threshold(threshold).build();

		return parley.listenJudge(settings, new MemoryTranscript());
	}

	private Parley parley(List<ChainSettings> chains, List<JudgeSettings> judges) {
		ParleySettings settings = new ParleySettings(List.of(CLAUDE, WILLOW, JEV), chains, judges, HealthSettings.defaults());

		return Parley.of(settings, List.of(scripted, judging), Clock.systemUTC());
	}
}
