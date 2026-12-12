package me.whereareiam.parley.common;

import me.whereareiam.parley.Agent;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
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
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ParleyTest {
	private static final ProviderSettings CLAUDE = ProviderSettings.builder().name("claude").protocol("scripted").key("key").build();
	private static final ProviderSettings WILLOW = ProviderSettings.builder().name("willow").protocol("scripted").key("key").build();

	private static final ModelReference WILLOW_GLM = ModelReference.parse("willow/glm");

	private final ScriptedProtocol scripted = new ScriptedProtocol();

	@Test
	void anAgent_AsksTheModelsOfItsChainInOrder() {
		scripted.model("claude", "opus").fails(402, "payment required");
		scripted.model("willow", "glm").says("hi");
		Parley parley = parley(new ChainSettings("smart", List.of(ModelReference.parse("claude/opus"), WILLOW_GLM)));

		AgentSettings settings = AgentSettings.builder().name("Yui").chain("smart").instructions("You are Yui.").build();
		Agent agent = parley.agent(settings, new MemoryTranscript(), List.of());

		assertEquals(WILLOW_GLM, agent.respond(new Exchange("m1", ChatScope.channel("1"), new Speaker("2", "Ann"), "hey")).getModel());
	}

	@Test
	void aChainNamingAnUnknownProvider_StopsTheBuild() {
		IllegalArgumentException refused = assertThrows(IllegalArgumentException.class,
				() -> parley(new ChainSettings("smart", List.of(ModelReference.parse("openai/gpt")))));

		assertTrue(refused.getMessage().contains("'openai'"), refused.getMessage());
	}

	@Test
	void anAgentOfAnUnknownChain_IsRefused() {
		Parley parley = parley(new ChainSettings("smart", List.of(ModelReference.parse("claude/opus"))));
		AgentSettings settings = AgentSettings.builder().name("Yui").chain("cheap").instructions("").build();

		assertThrows(IllegalArgumentException.class, () -> parley.agent(settings, new MemoryTranscript(), List.of()));
	}

	private Parley parley(ChainSettings chain) {
		ParleySettings settings = new ParleySettings(List.of(CLAUDE, WILLOW), List.of(chain), HealthSettings.defaults());

		return Parley.of(settings, List.of(scripted), Clock.systemUTC());
	}
}
