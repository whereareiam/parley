package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * {@code read_file}: lines of a text file of the sandbox, numbered, at most as many as the settings allow.
 */
public final class ReadFile extends FolderTool {
	private final int maxLines;

	/**
	 * Creates the tool.
	 *
	 * @param sandbox  the sandbox it reads
	 * @param maxLines the most lines one read returns
	 */
	public ReadFile(@NotNull Sandbox sandbox, int maxLines) {
		super(sandbox);
		this.maxLines = maxLines;
	}

	@Override
	public @NotNull Tool tool() {
		return Tool.named("read_file")
				.describedAs("Reads lines of a text file of your knowledge, numbered from 1, at most " + maxLines + " at once.")
				.text("path", "The file, relative to the knowledge folder")
				.optionalWhole("from", "The first line to read; 1 when left out")
				.optionalWhole("to", "The last line to read; as far as allowed when left out")
				.action(arguments -> onFolder(folder -> read(folder, arguments)));
	}

	private String read(Path folder, Tool.Arguments arguments) throws IOException {
		String written = arguments.text("path");
		Path file = SandboxPath.resolve(folder, written);
		if (!Files.isRegularFile(file)) throw new ToolArgumentException("'" + written + "' is a folder; list it with list_files.");

		List<String> lines;
		try {
			lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		} catch (MalformedInputException binary) {
			throw new ToolArgumentException("'" + written + "' is not a text file.");
		}

		int from = Math.max(1, arguments.optionalWhole("from").orElse(1));
		int last = from + maxLines - 1;
		int to = Math.min(lines.size(), Math.min(arguments.optionalWhole("to").orElse(last), last));
		if (from > lines.size()) return "'" + written + "' has only " + lines.size() + " lines.";

		String text = IntStream.rangeClosed(from, to)
				.mapToObj(number -> number + ": " + lines.get(number - 1))
				.collect(Collectors.joining("\n"));

		return to < lines.size() ? text + "\n(" + lines.size() + " lines in all)" : text;
	}
}
