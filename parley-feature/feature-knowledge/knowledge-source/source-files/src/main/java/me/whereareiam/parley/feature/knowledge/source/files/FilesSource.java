package me.whereareiam.parley.feature.knowledge.source.files;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.knowledge.KnowledgeSource;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.util.stream.Stream;

/**
 * A folder of the host's, such as notes or instructions meant for the agent alone, copied into the sandbox. Links are
 * not followed, so nothing outside the folder is copied.
 */
@RequiredArgsConstructor
public final class FilesSource implements KnowledgeSource {
	private final @NotNull String name;
	private final @NotNull Path folder;

	@Override
	public @NotNull String name() {
		return name;
	}

	@Override
	public void fill(@NotNull Path target) throws IOException {
		if (!Files.isDirectory(folder)) throw new IOException("The folder " + folder + " of the source '" + name + "' does not exist");

		try (Stream<Path> files = Files.walk(folder)) {
			for (Path file : (Iterable<Path>) files.filter(path -> Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS))::iterator) {
				Path copy = target.resolve(folder.relativize(file).toString());
				Files.createDirectories(copy.getParent());
				Files.copy(file, copy);
			}
		}
	}
}
