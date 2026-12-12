package me.whereareiam.parley.feature.knowledge.sandbox;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * The files of a sandbox put into an agent's instructions whole, read once per filling.
 */
final class PromptFiles {
	private final List<String> patterns;
	private final int maxCharacters;
	private final AtomicReference<Read> last = new AtomicReference<>();

	/**
	 * Creates the selection.
	 *
	 * @param patterns      glob patterns relative to the sandbox
	 * @param maxCharacters the most characters they may add together
	 */
	PromptFiles(@NotNull List<String> patterns, int maxCharacters) {
		this.patterns = List.copyOf(patterns);
		this.maxCharacters = maxCharacters;
	}

	/**
	 * The prompt files of a filling, each under its path.
	 *
	 * @param folder the filling's folder
	 * @return the text, or empty when no file matches
	 * @throws UncheckedIOException when a file cannot be read
	 */
	@NotNull Optional<String> read(@NotNull Path folder) {
		if (patterns.isEmpty()) return Optional.empty();

		Read read = last.get();
		if (read == null || !read.folder().equals(folder)) {
			read = new Read(folder, collect(folder));
			last.set(read);
		}

		return read.text().isEmpty() ? Optional.empty() : Optional.of(read.text());
	}

	private String collect(Path folder) {
		List<PathMatcher> matchers = patterns.stream().map(pattern -> folder.getFileSystem().getPathMatcher("glob:" + pattern)).toList();
		try (Stream<Path> files = Files.walk(folder)) {
			String text = files.filter(file -> Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS))
					.filter(file -> matchers.stream().anyMatch(matcher -> matcher.matches(folder.relativize(file))))
					.sorted()
					.map(file -> "# " + folder.relativize(file).toString().replace('\\', '/') + "\n\n" + content(file))
					.collect(Collectors.joining("\n\n"));

			return text.length() > maxCharacters ? text.substring(0, maxCharacters) : text;
		} catch (IOException exception) {
			throw new UncheckedIOException("The prompt files of " + folder + " cannot be read", exception);
		}
	}

	private static String content(Path file) {
		try {
			return Files.readString(file, StandardCharsets.UTF_8).strip();
		} catch (IOException exception) {
			throw new UncheckedIOException("The prompt file " + file + " cannot be read", exception);
		}
	}

	private record Read(Path folder, String text) {
	}
}
