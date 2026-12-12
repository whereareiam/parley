package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.feature.knowledge.sandbox.FolderSandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.TextSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SearchFilesTest {
	@TempDir
	Path root;

	private FolderSandbox sandbox;

	@BeforeEach
	void setUp() throws IOException {
		sandbox = new FolderSandbox(root, List.of(TextSource.part("repo", Map.of(
				"docs/build.md", "Build with ./gradlew build\nTest with ./gradlew test",
				"src/Main.java", "class Main { // gradlew is not here }"
		))), Clock.systemUTC());
		sandbox.refresh();
	}

	@Test
	void matchingLines_AreFoundIgnoringCaseWithTheirFileAndLine() {
		String found = new SearchFiles(sandbox, 10).tool().getAction().run("{\"query\":\"GRADLEW\"}");

		assertEquals("repo/docs/build.md:1: Build with ./gradlew build\nrepo/docs/build.md:2: Test with ./gradlew test\n"
				+ "repo/src/Main.java:1: class Main { // gradlew is not here }", found);
	}

	@Test
	void aSearch_StopsAtTheMostLinesAndSaysThereIsMore() {
		String found = new SearchFiles(sandbox, 1).tool().getAction().run("{\"query\":\"gradlew\",\"path\":\"repo/docs\"}");

		assertEquals("repo/docs/build.md:1: Build with ./gradlew build\n(more lines match; search more narrowly)", found);
	}

	@Test
	void aPathOutsideTheSandbox_IsAnsweredAsMissing() {
		String found = new SearchFiles(sandbox, 10).tool().getAction().run("{\"query\":\"root\",\"path\":\"../..\"}");

		assertEquals("There is no '../..' in the knowledge folder.", found);
	}
}
