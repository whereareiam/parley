package me.whereareiam.parley.testing;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ScriptedProtocolTest {
	@Test
	void aProvidersModel_IsTheScriptedModelTheTestSetUp() {
		ScriptedProtocol provider = new ScriptedProtocol();
		ScriptedModel opus = provider.model("claude", "opus");

		assertSame(opus, provider.model(ProviderSettings.builder().name("claude").protocol("scripted").key("k").build(), "opus",
				Thinking.modelDefault()));
	}

	@Test
	void theUsageAnAnswerIsGiven_IsReadBackWithTheCachesTokens() {
		Usage usage = Usage.builder().input(100).cacheRead(9000).cacheWritten(2000).output(20).build();
		ScriptedModel model = new ScriptedModel().says("hi", usage);

		assertEquals(usage, new ScriptedProtocol().usage(model.chat(ChatRequest.builder().messages(UserMessage.from("hi")).build())));
	}
}
