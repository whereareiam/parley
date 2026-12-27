package me.whereareiam.parley.model.judge;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CategoryTest {
	@Test
	void aName_IsKept() {
		assertEquals("off_topic", new Category("off_topic", "not about the board").getName());
	}

	@ParameterizedTest
	@ValueSource(strings = {"none", "", "Spam", "two words", "1st"})
	void aNameAnAnswerCouldNotBeReadBy_IsRefused(String name) {
		assertThrows(IllegalArgumentException.class, () -> new Category(name, "anything"));
	}
}
