package me.whereareiam.parley.testing;

import me.whereareiam.parley.exception.ToolArgumentException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TestArgumentsTest {
	@Test
	void arguments_AreReadAsParleyReadsAModels() {
		TestArguments arguments = new TestArguments(Map.of("note", "hi", "delta", 2, "options", List.of("a")));

		assertEquals("hi", arguments.text("note"));
		assertEquals(2, arguments.whole("delta"));
		assertEquals(List.of("a"), arguments.texts("options"));
		assertThrows(ToolArgumentException.class, () -> arguments.whole("note"));
		assertThrows(ToolArgumentException.class, () -> arguments.text("missing"));
	}
}
