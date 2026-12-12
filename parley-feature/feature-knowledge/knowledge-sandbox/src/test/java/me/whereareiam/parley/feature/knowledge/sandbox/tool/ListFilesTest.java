package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.feature.knowledge.sandbox.FolderSandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.TextSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ListFilesTest {
	@TempDir
	Path root;

	@Test
	void aFolder_IsListedWithItsFoldersMarked() throws IOException {
		Map<String, String> files = Map.of("README.md", "", "docs/a.md", "");
		FolderSandbox sandbox = new FolderSandbox(root, List.of(TextSource.part("repo", files)), Clock.systemUTC());
		ListFiles list = new ListFiles(sandbox);

		assertEquals("The knowledge folder is not filled yet.", list.tool().getAction().run("{}"));
		sandbox.refresh();
		assertEquals("repo/", list.tool().getAction().run("{}"));
		assertEquals("README.md\ndocs/", list.tool().getAction().run("{\"path\":\"repo\"}"));
	}
}
