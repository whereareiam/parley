package me.whereareiam.parley;

import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.judge.JudgeProtocol;
import me.whereareiam.parley.judge.ListenJudge;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.judge.JudgeSettings;
import me.whereareiam.parley.model.judge.Judgement;
import me.whereareiam.parley.model.judge.ListenSettings;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.testing.MemoryTranscript;
import me.whereareiam.parley.testing.ScriptedProtocol;
import org.junit.jupiter.api.Test;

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
	private static final Exchange HEY = new Exchange("m1", ChatScope.channel("1"), new Speaker("2", "Ann"), "hey");

	private final ScriptedProtocol scripted = new ScriptedProtocol();

	// A protocol that only judges, and holds every message meant with a probability of 0.7.
	private final JudgeProtocol judging = new JudgeProtocol() {
		@Override
		public String name() {
			return "judging";
		}

		@Override
		public Judge judge(ProviderSettings provider, String model) {
			return (scene, question) -> new Estimate(0.7, new Usage(30, 1));
		}
	};

	@Test
	void anAgent_AsksTheModelsOfItsChainInOrder() {
		scripted.model("claude", "opus").fails(402, "payment required");
		scripted.model("willow", "glm").says("hi");
		Parley parley = parley(List.of(new ChainSettings("smart", List.of(ModelReference.parse("claude/opus"), WILLOW_GLM))), List.of());

		AgentSettings settings = AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui.").build();
		Agent agent = parley.agent(settings, new MemoryTranscript(), List.of());

		assertEquals(WILLOW_GLM, agent.respond(HEY).getModel());
	}

	@Test
	void aChainNamingAnUnknownProvider_StopsTheBuild() {
		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
				() -> parley(List.of(new ChainSettings("smart", List.of(ModelReference.parse("openai/gpt")))), List.of()));

		assertTrue(refused.getMessage().contains("'openai'"), refused.getMessage());
	}

	@Test
	void anAgentOfAnUnknownChain_IsRefused() {
		Parley parley = parley(List.of(new ChainSettings("smart", List.of(ModelReference.parse("claude/opus")))), List.of());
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
		assertEquals(new Usage(30, 1), low.getUsage());
	}

	@Test
	void aJudgeOverAChain_AsksItsModelsForYesOrNo() {
		scripted.model("willow", "glm").says("No.");
		ChainSettings cheap = new ChainSettings("cheap", List.of(WILLOW_GLM));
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
		List<ChainSettings> chains = List.of(new ChainSettings("smart", List.of(ModelReference.parse("jev/jev-latest"))));

		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class, () -> parley(chains, List.of()));

		assertTrue(refused.getMessage().contains("has no chat models"), refused.getMessage());
	}

	@Test
	void aListenJudgeOfAnUnknownJudge_IsRefused() {
		Parley parley = parley(List.of(), List.of());

		assertThrows(IllegalArgumentException.class, () -> listen(parley, "jev", 0.5));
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
