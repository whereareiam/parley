package me.whereareiam.parley.model.feature;

import dev.langchain4j.agent.tool.ToolSpecification;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ToolTest {
	@Test
	void aWrittenTool_TellsTheModelItsParametersAndWhichAreNeeded() {
		Tool tool = Tool.named("read_file")
				.describedAs("Reads a file.")
				.text("path", "The file")
				.optionalWhole("from", "The first line")
				.texts("tags", "Tags")
				.action(arguments -> "ok");

		ToolSpecification specification = tool.getSpecification();
		assertEquals("read_file", specification.name());
		assertEquals("Reads a file.", specification.description());
		assertEquals(List.of("path", "from", "tags"), List.copyOf(specification.parameters().properties().keySet()));
		assertEquals(List.of("path", "tags"), specification.parameters().required());
	}
}
