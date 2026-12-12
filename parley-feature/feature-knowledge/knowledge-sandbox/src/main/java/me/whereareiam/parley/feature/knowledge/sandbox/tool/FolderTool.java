package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;

/**
 * A tool that reads the sandbox's current folder. A mistake the model can correct, such as a path that does not
 * exist, is a {@link ToolArgumentException}; a folder that cannot be read is the host's fault and thrown.
 */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class FolderTool {
	private final @NotNull Sandbox sandbox;

	/**
	 * The tool, as an agent's feature contributes it.
	 *
	 * @return the tool
	 */
	public abstract @NotNull Tool tool();

	/**
	 * Runs a tool on the sandbox's current folder.
	 *
	 * @param run what the tool does with the folder
	 * @return the result the model reads
	 * @throws ToolArgumentException when the sandbox was never filled
	 * @throws UncheckedIOException  when the folder cannot be read
	 */
	protected final @NotNull String onFolder(@NotNull FolderRun run) {
		Path folder = sandbox.folder().orElseThrow(() -> new ToolArgumentException("The knowledge folder is not filled yet."));
		try {
			return run.run(folder);
		} catch (IOException exception) {
			throw new UncheckedIOException("The knowledge folder " + folder + " cannot be read", exception);
		}
	}

	/**
	 * What a tool does with the sandbox's folder.
	 */
	@FunctionalInterface
	protected interface FolderRun {
		/**
		 * Runs on the folder.
		 *
		 * @param folder the folder
		 * @return the result the model reads
		 * @throws IOException when the folder cannot be read
		 */
		@NotNull String run(@NotNull Path folder) throws IOException;
	}
}
