package me.whereareiam.parley.feature.trigger.conditia;

import me.whereareiam.conditia.Conditions;
import me.whereareiam.conditia.Place;
import me.whereareiam.conditia.common.ConditionsOptions;
import me.whereareiam.conditia.common.DefaultConditions;
import me.whereareiam.conditia.model.Situation;
import me.whereareiam.conditia.testing.TestRequirements;
import me.whereareiam.conditia.testing.TestSettings;
import me.whereareiam.parley.feature.trigger.conditia.type.PatternCondition;
import me.whereareiam.parley.feature.trigger.conditia.type.QuietCondition;
import me.whereareiam.parley.feature.trigger.conditia.type.WordsCondition;
import me.whereareiam.parley.feature.trigger.model.Heard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TriggerTypesTest {
	private Conditions conditions;

	@BeforeEach
	void setUp() {
		TestSettings settings = new TestSettings()
				.read(WordsCondition.Settings.class, node -> new WordsCondition.Settings(TestSettings.texts(node, "words")))
				.read(PatternCondition.Settings.class, node -> new PatternCondition.Settings(TestSettings.text(node, "pattern")))
				.read(QuietCondition.Settings.class, node -> new QuietCondition.Settings(TestSettings.text(node, "at-least")));
		conditions = new DefaultConditions(ConditionsOptions.builder().reader(settings).build());
		TriggerTypes.all().forEach(conditions::register);
	}

	@Test
	void aWord_TriggersAsAWordOfItsOwnInAnyCase() {
		Place place = place("- words: [yui, юи]");

		assertTrue(heard(place, "so YUI, what now?", false, false, null));
		assertTrue(heard(place, "юи привет", false, false, null));
		assertFalse(heard(place, "yuiko is here", false, false, null));
	}

	@Test
	void aMentionOrAReply_TriggersWithAny() {
		Place place = place("- any: [mention:, reply:]");

		assertTrue(heard(place, "hi", true, false, null));
		assertTrue(heard(place, "hi", false, true, null));
		assertFalse(heard(place, "hi", false, false, null));
	}

	@Test
	void aQuestionAfterAQuietChat_TriggersWhenBothHold() {
		Place place = place("""
				- pattern: "\\\\?$"
				- quiet: 10m
				""");

		assertTrue(heard(place, "anyone here?", false, false, Duration.ofMinutes(12)));
		assertFalse(heard(place, "anyone here?", false, false, Duration.ofMinutes(2)));
		assertFalse(heard(place, "anyone here?", false, false, null));
		assertFalse(heard(place, "hello", false, false, Duration.ofHours(1)));
	}

	@Test
	void aSpanNotWrittenAsOne_IsRefused() {
		assertThrows(IllegalArgumentException.class, () -> new QuietCondition.Settings("ten minutes"));
		assertThrows(IllegalArgumentException.class, () -> new QuietCondition.Settings("10m and more"));
	}

	private Place place(String yaml) {
		return conditions.place("agents.chatty.triggers", TestRequirements.yaml(yaml), TriggerParts.HEARD);
	}

	private static boolean heard(Place place, String text, boolean mention, boolean reply, Duration quiet) {
		return place.check(Situation.of(TriggerParts.HEARD, new Heard(text, mention, reply, quiet))).passed();
	}
}
