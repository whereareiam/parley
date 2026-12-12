package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.charset.MalformedInputException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Stream;

/**
 * {@code search_files}: the lines of the sandbox's text files that contain some words, ignoring case, each with its
 * file and line number, at most as many as the settings allow.
 */
public final class SearchFiles extends FolderTool {
	private final int maxResults;

	/**
	 * Creates the tool.
	 *
	 * @param sandbox    the sandbox it reads
	 * @param maxResults the most lines one search returns
	 */
	public SearchFiles(@NotNull Sandbox sandbox, int maxResults) {
		super(sandbox);
		this.maxResults = maxResults;
	}

	@Override
	protected @NotNull ToolSpecification specification() {
		return ToolSpecification.builder()
				.name("search_files")
				.description("Finds lines of your knowledge's text files that contain the words, ignoring case; "
						+ "at most " + maxResults + " lines, each as path:line: text.")
				.parameters(JsonObjectSchema.builder()
						.addStringProperty("query", "The words to find, as they are written in the files")
						.addStringProperty("path", "A folder to search in, relative to the knowledge folder; empty for all")
						.required("query")
						.build())
				.build();
	}

	@Override
	protected @NotNull String run(@NotNull Path folder, @NotNull Arguments arguments) throws IOException {
		String query = arguments.text("query", "").toLowerCase(Locale.ROOT);
		if (query.isBlank()) throw new IllegalArgumentException("query must not be empty.");

		List<String> found = new ArrayList<>();
		try (Stream<Path> walk = Files.walk(SandboxPath.resolve(folder, arguments.text("path", "")))) {
			Stream<Path> files = walk.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)).sorted();
			for (Path file : (Iterable<Path>) files::iterator)
				if (search(folder, file, query, found)) return String.join("\n", found) + "\n(more lines match; search more narrowly)";
		}

		return found.isEmpty() ? "Nothing contains '" + query + "'." : String.join("\n", found);
	}

	// Whether the results are full.
	private boolean search(Path folder, Path file, String query, List<String> found) throws IOException {
		List<String> lines;
		try {
			lines = Files.readAllLines(file, StandardCharsets.UTF_8);
		} catch (MalformedInputException binary) {
			return false;
		}

		String written = SandboxPath.written(folder, file);
		for (int number = 0; number < lines.size(); number++) {
			if (!lines.get(number).toLowerCase(Locale.ROOT).contains(query)) continue;
			if (found.size() == maxResults) return true;

			found.add(written + ":" + (number + 1) + ": " + lines.get(number).strip());
		}

		return false;
	}
}
