package me.whereareiam.parley.feature.knowledge.sandbox;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.threeten.extra.MutableClock;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FolderSandboxTest {
	@TempDir
	Path root;

	private MutableClock clock;

	@BeforeEach
	void setUp() {
		clock = MutableClock.of(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);
	}

	@Test
	void aSandboxNeverFilled_HasNoFolderUntilItIsFilledOnce() throws IOException {
		FolderSandbox sandbox = new FolderSandbox(root, List.of(TextSource.part("notes", Map.of("AGENT.md", "Be kind."))), clock);
		assertTrue(sandbox.folder().isEmpty());

		sandbox.fillOnce();

		assertEquals("Be kind.", Files.readString(sandbox.folder().orElseThrow().resolve("notes/AGENT.md")));
		assertEquals(clock.instant(), sandbox.filledAt().orElseThrow());
	}

	@Test
	void aRefresh_ReplacesTheFillingAndRemovesTheOldOne() throws IOException {
		FolderSandbox sandbox = new FolderSandbox(root, List.of(TextSource.part("notes", Map.of("a.md", "a"))), clock);
		sandbox.refresh();
		Path first = sandbox.folder().orElseThrow();
		clock.add(Duration.ofMinutes(5));

		sandbox.refresh();

		assertTrue(Files.notExists(first));
		assertEquals(List.of(sandbox.folder().orElseThrow()), children());
	}

	@Test
	void aFailingSource_LeavesTheOldFilling() throws IOException {
		new FolderSandbox(root, List.of(TextSource.part("notes", Map.of("a.md", "a"))), clock).refresh();
		clock.add(Duration.ofMinutes(5));
		FolderSandbox failing = new FolderSandbox(root, List.of(TextSource.part("notes", Map.of("FAIL", ""))), clock);
		Path kept = failing.folder().orElseThrow();

		assertThrows(IOException.class, failing::refresh);

		assertEquals(List.of(kept), children());
		assertEquals(kept, failing.folder().orElseThrow());
	}

	private List<Path> children() throws IOException {
		try (Stream<Path> children = Files.list(root)) {
			return children.toList();
		}
	}
}
