package me.whereareiam.parley.model.answer;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsageTest {
	@Test
	void usages_AddUpEachCountOnItsOwn() {
		Usage first = Usage.builder().input(100).cacheRead(9000).cacheWritten(2000).output(20).build();
		Usage second = Usage.builder().input(50).cacheRead(11_000).output(5).build();

		Usage both = first.plus(second);

		assertEquals(Usage.builder().input(150).cacheRead(20_000).cacheWritten(2000).output(25).build(), both);
		assertEquals(22_175, both.total());
		assertEquals(0, Usage.none().total());
	}
}
