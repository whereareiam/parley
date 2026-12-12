package me.whereareiam.parley.feature.knowledge.sandbox;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

/**
 * Removes from a source's folder the files its part does not include, and the folders left empty, so a sandbox keeps
 * only what its agent should read. Links are removed whatever they point at.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class Pruning {
	/**
	 * Prunes a folder.
	 *
	 * @param folder   the source's folder
	 * @param patterns the glob patterns of the files to keep; every file when there are none
	 * @throws IOException when the folder cannot be read or changed
	 */
	static void prune(@NotNull Path folder, @NotNull List<String> patterns) throws IOException {
		List<PathMatcher> matchers = patterns.stream().map(pattern -> folder.getFileSystem().getPathMatcher("glob:" + pattern)).toList();
		try (Stream<Path> paths = Files.walk(folder)) {
			for (Path path : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator)
				if (!path.equals(folder) && !kept(folder, path, matchers))
					Files.delete(path);
		}
	}

	private static boolean kept(Path folder, Path path, List<PathMatcher> matchers) throws IOException {
		if (Files.isSymbolicLink(path)) return false;

		if (Files.isDirectory(path)) {
			try (Stream<Path> children = Files.list(path)) {
				return children.findAny().isPresent();
			}
		}

		return matchers.isEmpty() || matchers.stream().anyMatch(matcher -> matcher.matches(folder.relativize(path)));
	}
}
