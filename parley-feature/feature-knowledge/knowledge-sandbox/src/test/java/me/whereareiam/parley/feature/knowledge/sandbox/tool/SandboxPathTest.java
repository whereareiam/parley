package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import me.whereareiam.parley.exception.ToolArgumentException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SandboxPathTest {
	@TempDir
	Path temporary;

	@Test
	void aLinkLeadingOutOfTheFolder_IsRefused() throws IOException {
		Path folder = Files.createDirectories(temporary.resolve("sandbox"));
		Path secret = Files.writeString(temporary.resolve("secret.txt"), "key");
		Files.createSymbolicLink(folder.resolve("link.txt"), secret);

		assertThrows(ToolArgumentException.class, () -> SandboxPath.resolve(folder, "link.txt"));
		assertThrows(ToolArgumentException.class, () -> SandboxPath.resolve(folder, "/etc/passwd"));
	}

	@Test
	void aPathInsideTheFolder_IsWrittenRelativeToIt() throws IOException {
		Path folder = Files.createDirectories(temporary.resolve("sandbox"));
		Path file = Files.writeString(Files.createDirectories(folder.resolve("docs")).resolve("a.md"), "");

		assertEquals("docs/a.md", SandboxPath.written(folder, SandboxPath.resolve(folder, "docs/../docs/a.md")));
		assertEquals(file.toRealPath(), SandboxPath.resolve(folder, "docs/a.md"));
	}
}
