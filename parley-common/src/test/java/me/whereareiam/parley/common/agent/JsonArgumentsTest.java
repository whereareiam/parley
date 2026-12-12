package me.whereareiam.parley.common.agent;

import me.whereareiam.parley.exception.ToolArgumentException;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JsonArgumentsTest {
	@Test
	void theModelsArguments_AreReadByKind() {
		JsonArguments arguments = JsonArguments.read("{\"note\":\"builds castles\",\"from\":3,\"options\":[\"a\",\"b\"]}");

		assertEquals("builds castles", arguments.text("note"));
		assertEquals(OptionalInt.of(3), arguments.optionalWhole("from"));
		assertEquals(List.of("a", "b"), arguments.texts("options"));
		assertEquals(Optional.empty(), arguments.optionalText("path"));
	}

	@Test
	void aMissingOrWronglyTypedArgument_IsAMistakeNamingIt() {
		JsonArguments arguments = JsonArguments.read("{\"delta\":\"lots\",\"from\":2.5}");

		ToolArgumentException delta = assertThrows(ToolArgumentException.class, () -> arguments.whole("delta"));
		assertEquals("delta must be a whole number.", delta.getMessage());
		assertEquals("from must be a whole number.", assertThrows(ToolArgumentException.class, () -> arguments.whole("from")).getMessage());
		assertEquals("note is needed.", assertThrows(ToolArgumentException.class, () -> arguments.text("note")).getMessage());
	}

	@Test
	void argumentsThatAreNoJsonObject_AreAMistake() {
		assertThrows(ToolArgumentException.class, () -> JsonArguments.read("not json"));
		assertThrows(ToolArgumentException.class, () -> JsonArguments.read("[1, 2]"));
	}
}
