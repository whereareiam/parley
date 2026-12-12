package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.knowledge.sandbox.FolderSandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.TextSource;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ReadFileTest {
	@TempDir
	Path root;

	private FolderSandbox sandbox;

	@BeforeEach
	void setUp() throws IOException {
		sandbox = new FolderSandbox(root, List.of(TextSource.part("notes", Map.of("faq.md", "one\ntwo\nthree\nfour"))), Clock.systemUTC());
		sandbox.refresh();
	}

	@Test
	void lines_AreReadNumberedAndCutAtTheMost() {
		String read = new ReadFile(sandbox, 2).tool().getAction().run(new TestArguments(Map.of("path", "notes/faq.md", "from", 2)));

		assertEquals("2: two\n3: three\n(4 lines in all)", read);
	}

	@Test
	void aFolder_IsNotRead() {
		Tool.Action read = new ReadFile(sandbox, 10).tool().getAction();

		TestArguments arguments = new TestArguments(Map.of("path", "notes"));

		ToolArgumentException mistake = assertThrows(ToolArgumentException.class, () -> read.run(arguments));

		assertEquals("'notes' is a folder; list it with list_files.", mistake.getMessage());
	}
}
