package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.parley.exception.ToolArgumentException;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * A path a model gave, resolved inside the sandbox's folder. A path that leads outside it, by {@code ..}, an absolute
 * path or a link, is refused.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SandboxPath {
	/**
	 * Resolves a path.
	 *
	 * @param folder  the sandbox's folder
	 * @param written the path the model gave, relative to the folder
	 * @return the real path inside the folder
	 * @throws ToolArgumentException when it leads outside the folder or does not exist
	 * @throws IOException              when it cannot be read
	 */
	static @NotNull Path resolve(@NotNull Path folder, @NotNull String written) throws IOException {
		Path root = folder.toRealPath();
		Path path = root.resolve(written.isBlank() ? "." : written).normalize();
		if (!path.startsWith(root) || !Files.exists(path)) throw missing(written);

		Path real = path.toRealPath();
		if (!real.startsWith(root)) throw missing(written);

		return real;
	}

	private static ToolArgumentException missing(String written) {
		return new ToolArgumentException("There is no '" + written + "' in the knowledge folder.");
	}

	/**
	 * A path as the model reads it: relative to the folder, with forward slashes.
	 *
	 * @param folder the sandbox's folder
	 * @param path   a real path inside it
	 * @return the relative path
	 * @throws IOException when the folder cannot be read
	 */
	static @NotNull String written(@NotNull Path folder, @NotNull Path path) throws IOException {
		return folder.toRealPath().relativize(path).toString().replace('\\', '/');
	}
}
