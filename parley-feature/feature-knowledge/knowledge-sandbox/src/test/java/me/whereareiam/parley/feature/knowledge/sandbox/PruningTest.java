package me.whereareiam.parley.feature.knowledge.sandbox;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PruningTest {
	@TempDir
	Path folder;

	@TempDir
	Path outside;

	@Test
	void onlyTheIncludedFiles_StayAndEmptiedFoldersGo() throws IOException {
		write("docs/guide.md");
		write("src/main/java/Foo.java");
		write("src/main/resources/logo.png");

		Pruning.prune(folder, List.of("docs/**", "**/*.java"));

		assertEquals(List.of("docs", "docs/guide.md", "src", "src/main", "src/main/java", "src/main/java/Foo.java"), paths());
	}

	@Test
	void noPatterns_KeepEveryFileButNoLink() throws IOException {
		write("a.txt");
		Files.createSymbolicLink(folder.resolve("secret"), Files.writeString(outside.resolve("secret.txt"), "key"));

		Pruning.prune(folder, List.of());

		assertEquals(List.of("a.txt"), paths());
	}

	private void write(String path) throws IOException {
		Path file = folder.resolve(path);
		Files.createDirectories(file.getParent());
		Files.writeString(file, path);
	}

	private List<String> paths() throws IOException {
		try (Stream<Path> paths = Files.walk(folder)) {
			return paths.filter(path -> !path.equals(folder))
					.map(path -> folder.relativize(path).toString().replace('\\', '/'))
					.sorted()
					.toList();
		}
	}
}
