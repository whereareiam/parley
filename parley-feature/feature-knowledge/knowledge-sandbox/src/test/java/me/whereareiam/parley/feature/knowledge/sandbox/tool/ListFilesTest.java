package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.knowledge.sandbox.FolderSandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.TextSource;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ListFilesTest {
	@TempDir
	Path root;

	@Test
	void aFolder_IsListedWithItsFoldersMarked() throws IOException {
		Map<String, String> files = Map.of("README.md", "", "docs/a.md", "");
		FolderSandbox sandbox = new FolderSandbox(root, List.of(TextSource.part("repo", files)), Clock.systemUTC());
		ListFiles list = new ListFiles(sandbox);

		Tool.Action action = list.tool().getAction();

		assertThrows(ToolArgumentException.class, () -> action.run(new TestArguments(Map.of())));
		sandbox.refresh();
		assertEquals("repo/", action.run(new TestArguments(Map.of())));
		assertEquals("README.md\ndocs/", action.run(new TestArguments(Map.of("path", "repo"))));
	}
}
