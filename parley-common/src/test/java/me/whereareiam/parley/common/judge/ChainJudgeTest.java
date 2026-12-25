package me.whereareiam.parley.common.judge;

import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import me.whereareiam.parley.common.chain.Health;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.testing.ScriptedModel;
import me.whereareiam.parley.testing.ScriptedProtocol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChainJudgeTest {
	private static final ScriptedProtocol PROTOCOL = new ScriptedProtocol();
	private static final ModelReference MODEL = ModelReference.parse("willow/glm");

	private ScriptedModel model;
	private ChainJudge judge;

	@BeforeEach
	void setUp() {
		model = new ScriptedModel();
		Health health = new Health(HealthSettings.defaults(), Clock.systemUTC());
		ProviderChain.Link link = new ProviderChain.Link(MODEL, model, List.of(), PROTOCOL, 0);
		judge = new ChainJudge(new ProviderChain("cheap", List.of(link), health));
	}

	@Test
	void aYes_IsCertainAndTheChatAndQuestionAreAsked() {
		model.says("Yes.", 90, 1);

		Estimate estimate = judge.estimate("Ann: hey yui", "Is it meant for Yui?");

		List<ChatMessage> messages = model.requests().getFirst().messages();
		assertEquals(1, estimate.getProbability());
		assertEquals(Usage.builder().input(90).output(1).build(), estimate.getUsage());
		assertEquals(SystemMessage.from(ChainJudge.INSTRUCTIONS), messages.getFirst());
		assertEquals(UserMessage.from("Ann: hey yui\n\nQuestion: Is it meant for Yui?"), messages.get(1));
	}

	@Test
	void aNo_IsCertainNot() {
		model.says(" no");

		assertEquals(0, judge.estimate("Ann: hi Bob", "Is it meant for Yui?").getProbability());
	}

	@Test
	void aWordInBold_IsRead() {
		model.says("**Yes**");
		model.says("**No**");

		assertEquals(1, judge.estimate("Ann: hey yui", "Is it meant for Yui?").getProbability());
		assertEquals(0, judge.estimate("Ann: hi Bob", "Is it meant for Yui?").getProbability());
	}

	@Test
	void theAnswerAfterTheReasoning_Counts() {
		model.says("No other name is in it, so it is said to Yui.\n\nAnswer: yes");
		model.says("Yes, it says hey, but to Bob.\n\nAnswer: no");

		assertEquals(1, judge.estimate("Ann: hey", "Is it meant for Yui?").getProbability());
		assertEquals(0, judge.estimate("Ann: hey Bob", "Is it meant for Yui?").getProbability());
	}

	@Test
	void reasoningWithoutAnAnswer_Fails() {
		model.says("No other name is in it, so it could be said to Yui.");

		assertThrows(JudgeFailedException.class, () -> judge.estimate("Ann: hi", "?"));
	}

	@Test
	void anAnswerThatIsNeitherYesNorNo_Fails() {
		model.says("Maybe");

		JudgeFailedException failure = assertThrows(JudgeFailedException.class, () -> judge.estimate("Ann: hi", "?"));

		assertEquals(MODEL.toString(), failure.getJudge());
		assertTrue(failure.getDetail().contains("Maybe"), failure.getDetail());
	}
}
