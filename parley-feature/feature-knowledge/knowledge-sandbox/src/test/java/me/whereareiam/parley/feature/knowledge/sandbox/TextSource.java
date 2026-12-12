package me.whereareiam.parley.feature.knowledge.sandbox;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.knowledge.KnowledgeSource;
import me.whereareiam.parley.feature.knowledge.sandbox.model.SandboxPart;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * A source of the sandbox's tests: files of given text, by their paths. A file named {@code FAIL} makes it fail
 * instead.
 */
@RequiredArgsConstructor
public final class TextSource implements KnowledgeSource {
	private final @NotNull String name;
	private final @NotNull Map<String, String> files;

	/**
	 * A part of a sandbox that keeps every file of a text source.
	 *
	 * @param name  the source's folder
	 * @param files the files' texts by their paths
	 * @return the part
	 */
	public static @NotNull SandboxPart part(@NotNull String name, @NotNull Map<String, String> files) {
		return new SandboxPart(new TextSource(name, files), List.of());
	}

	@Override
	public @NotNull String name() {
		return name;
	}

	@Override
	public void fill(@NotNull Path folder) throws IOException {
		if (files.containsKey("FAIL")) throw new IOException("The source cannot be read");

		for (Map.Entry<String, String> file : files.entrySet()) {
			Path path = folder.resolve(file.getKey());
			Files.createDirectories(path.getParent());
			Files.writeString(path, file.getValue());
		}
	}
}
