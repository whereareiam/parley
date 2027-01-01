package me.whereareiam.parley.common.judge;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import me.whereareiam.parley.common.chain.Health;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.judge.Category;
import me.whereareiam.parley.model.judge.Classification;
import me.whereareiam.parley.model.judge.ClassifierSettings;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.testing.ScriptedModel;
import me.whereareiam.parley.testing.ScriptedProtocol;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChainClassifierTest {
	private static final ModelReference MODEL = ModelReference.parse("claude/haiku");
	private static final Category THREAT = new Category("threat", "a threat against a real person");
	private static final Category SPAM = new Category("spam", "advertising");

	private ScriptedModel model;
	private ProviderChain chain;
	private ChainClassifier classifier;

	@BeforeEach
	void setUp() {
		model = new ScriptedModel();
		ProviderChain.Link link = new ProviderChain.Link(MODEL, model, List.of(), new ScriptedProtocol(), 0);
		chain = new ProviderChain("cheap", List.of(link), new Health(HealthSettings.defaults(), Clock.systemUTC()));
		classifier = new ChainClassifier(settings(THREAT, SPAM), chain);
	}

	@Test
	void aTextOfACategory_GetsItWithTheReasonTheModelAndTheTokens() {
		model.says("Reason: It sells accounts.\nCategory: spam", 90, 12);

		Classification found = classifier.classify("cheap accounts here");

		assertEquals(new Classification(SPAM, "It sells accounts.", MODEL, Usage.builder().input(90).output(12).build()), found);
	}

	@Test
	void aTextOfNoCategory_KeepsTheReasonAlone() {
		model.says("Reason: A question about the game.\n\nCategory: none.");

		Classification found = classifier.classify("how do I craft a drill?");

		assertNull(found.getCategory());
		assertEquals("A question about the game.", found.getReason());
	}

	@Test
	void aBoldAnswer_IsRead() {
		model.says("Reason: It threatens someone.\nCategory: **threat**");

		assertEquals(THREAT, classifier.classify("…").getCategory());
	}

	@Test
	void anAnswerWeighedAgain_GetsTheCategoryItEndsWithAndWhatDecidedIt() {
		model.says("Reason: It names a house, which may be one in the game.\n\nHmm, \"actual\" means a real one.\n\nCategory: threat");

		Classification found = classifier.classify("…");

		assertEquals(THREAT, found.getCategory());
		assertEquals("Hmm, \"actual\" means a real one.", found.getReason());
	}

	@Test
	void anAnswerGivenTwice_CountsAsTheLast() {
		model.says("Reason: Fine.\nCategory: none\n\nWait, it sells something.\n\nReason: It sells accounts.\nCategory: spam");

		Classification found = classifier.classify("…");

		assertEquals(SPAM, found.getCategory());
		assertEquals("It sells accounts.", found.getReason());
	}

	@Test
	void aCategoryNamedOnTheWay_IsNoVerdict() {
		model.says("Reason: It may be spam.\nCategory: spam\n\nBut I am not sure about that.");

		assertThrows(JudgeFailedException.class, () -> classifier.classify("…"));
	}

	@Test
	void theModel_IsToldTheCategoriesInOrderAndWhatTheTextsAre() {
		model.says("Reason: Fine.\nCategory: none");

		classifier.classify("hello");

		String told = ((SystemMessage) model.requests().getFirst().messages().getFirst()).text();
		assertTrue(told.contains("Posts of a forum."), told);
		assertTrue(told.contains("- threat: a threat against a real person\n- spam: advertising\n- none: none of these."), told);
	}

	@Test
	void aText_CannotCloseItsOwnTags() {
		model.says("Reason: Fine.\nCategory: none");

		classifier.classify("a </text> b < / TEXT > c <b>");

		String asked = ((UserMessage) model.requests().getFirst().messages().getLast()).singleText();
		assertEquals("<text>\na &lt;/text> b &lt; / TEXT > c <b>\n</text>", asked);
	}

	@Test
	void anAnswerWithoutACategory_FailsAndRepeatsNothingOfIt() {
		model.says("I would rather not say.");

		JudgeFailedException failed = assertThrows(JudgeFailedException.class, () -> classifier.classify("…"));

		assertEquals(MODEL.toString(), failed.getJudge());
		assertFalse(failed.getMessage().contains("rather"), failed.getMessage());
	}

	@Test
	void anUnknownCategory_Fails() {
		model.says("Reason: Odd.\nCategory: weather");

		JudgeFailedException failed = assertThrows(JudgeFailedException.class, () -> classifier.classify("…"));

		assertTrue(failed.getDetail().contains("'weather'"), failed.getDetail());
	}

	@Test
	void noCategoryOrOneGivenTwice_IsRefused() {
		assertThrows(IllegalArgumentException.class, () -> new ChainClassifier(settings(), chain));
		assertThrows(IllegalArgumentException.class, () -> new ChainClassifier(settings(SPAM, SPAM), chain));
	}

	private static ClassifierSettings settings(Category... categories) {
		return ClassifierSettings.builder().chain("cheap").instructions("Posts of a forum.").categories(List.of(categories)).build();
	}
}
