package me.whereareiam.parley.feature.knowledge.source.files;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FilesSourceTest {
	@TempDir
	Path notes;

	@TempDir
	Path folder;

	@TempDir
	Path outside;

	@Test
	void theFolder_IsCopiedIntoTheSandboxWithoutItsLinks() throws IOException {
		Files.writeString(Files.createDirectories(notes.resolve("faq")).resolve("roles.md"), "Pick them with /topics.");
		Files.createSymbolicLink(notes.resolve("secret"), Files.writeString(outside.resolve("secret.txt"), "key"));

		new FilesSource("notes", notes).fill(folder);

		assertEquals("Pick them with /topics.", Files.readString(folder.resolve("faq/roles.md")));
		assertFalse(Files.exists(folder.resolve("secret")));
	}

	@Test
	void aMissingFolder_FailsTheFilling() {
		FilesSource source = new FilesSource("notes", notes.resolve("missing"));

		assertThrows(IOException.class, () -> source.fill(folder));
	}
}
