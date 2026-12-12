package me.whereareiam.parley.model.answer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsageTest {
	@Test
	void usages_AddUpReadAndWrittenTokens() {
		Usage usage = new Usage(100, 20).plus(new Usage(50, 5));

		assertEquals(new Usage(150, 25), usage);
		assertEquals(175, usage.total());
		assertEquals(0, Usage.none().total());
	}
}
