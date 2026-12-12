package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import me.whereareiam.parley.model.feature.Tool;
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
	public @NotNull Tool tool() {
		return Tool.named("list_files")
				.describedAs("Lists the files and folders directly in a folder of your knowledge; folders end with a slash.")
				.optionalText("path", "The folder, relative to the knowledge folder; its top when left out")
				.action(arguments -> onFolder(folder -> list(folder, arguments.optionalText("path").orElse(""))));
	}

	private static String list(Path folder, String written) throws IOException {
		Path directory = SandboxPath.resolve(folder, written);
		if (!Files.isDirectory(directory)) throw new ToolArgumentException("'" + written + "' is a file; read it with read_file.");

		try (Stream<Path> children = Files.list(directory)) {
			String listing = children.sorted()
					.map(child -> child.getFileName() + (Files.isDirectory(child) ? "/" : ""))
					.collect(Collectors.joining("\n"));

			return listing.isEmpty() ? "The folder is empty." : listing;
		}
	}
}
