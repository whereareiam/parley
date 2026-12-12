package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * {@code list_files}: the files and folders directly in a folder of the sandbox, folders marked with a slash.
 */
public final class ListFiles extends FolderTool {
	/**
	 * Creates the tool.
	 *
	 * @param sandbox the sandbox it reads
	 */
	public ListFiles(@NotNull Sandbox sandbox) {
		super(sandbox);
	}

	@Override
	protected @NotNull ToolSpecification specification() {
		return ToolSpecification.builder()
				.name("list_files")
				.description("Lists the files and folders directly in a folder of your knowledge; folders end with a slash.")
				.parameters(JsonObjectSchema.builder()
						.addStringProperty("path", "The folder, relative to the knowledge folder; empty for its top")
						.build())
				.build();
	}

	@Override
	protected @NotNull String run(@NotNull Path folder, @NotNull Arguments arguments) throws IOException {
		String written = arguments.text("path", "");
		Path directory = SandboxPath.resolve(folder, written);
		if (!Files.isDirectory(directory)) throw new IllegalArgumentException("'" + written + "' is a file; read it with read_file.");

		try (Stream<Path> children = Files.list(directory)) {
			String listing = children.sorted()
					.map(child -> child.getFileName() + (Files.isDirectory(child) ? "/" : ""))
					.collect(Collectors.joining("\n"));

			return listing.isEmpty() ? "The folder is empty." : listing;
		}
	}
}
