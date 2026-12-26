package me.whereareiam.parley.model.provider;

import me.whereareiam.parley.type.Effort;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ThinkingTest {
	@Test
	void anEffortWithoutRoom_GetsTheDefault() {
		assertEquals(Thinking.DEFAULT_ROOM, Thinking.of(Effort.LOW).getRoom());
	}

	@Test
	void off_NeedsNoRoom() {
		assertEquals(Thinking.off(), Thinking.of(Effort.OFF, 1024));
		assertEquals(0, Thinking.off().getRoom());
	}

	@Test
	void aNegativeRoom_IsRefused() {
		assertThrows(IllegalArgumentException.class, () -> Thinking.of(Effort.LOW, -1));
	}

	@Test
	void aChainsModelWithoutThinking_ThinksByItsOwnDefault() {
		assertEquals(new ChainModel(new ModelReference("claude", "claude-opus-5-6"), Thinking.modelDefault()),
				ChainModel.parse("claude/claude-opus-5-6"));
	}
}
