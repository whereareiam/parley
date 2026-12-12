package me.whereareiam.parley.model.provider;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ModelReferenceTest {
	@Test
	void aReference_IsReadAtItsFirstSlash() {
		ModelReference reference = ModelReference.parse("willow/deepseek/v4.1-flash");

		assertEquals(new ModelReference("willow", "deepseek/v4.1-flash"), reference);
		assertEquals("willow/deepseek/v4.1-flash", reference.toString());
	}

	@Test
	void aReferenceWithoutProviderOrModel_IsRefused() {
		assertThrows(IllegalArgumentException.class, () -> ModelReference.parse("claude-opus-5-5"));
		assertThrows(IllegalArgumentException.class, () -> ModelReference.parse("/opus"));
		assertThrows(IllegalArgumentException.class, () -> ModelReference.parse("claude/"));
	}
}
