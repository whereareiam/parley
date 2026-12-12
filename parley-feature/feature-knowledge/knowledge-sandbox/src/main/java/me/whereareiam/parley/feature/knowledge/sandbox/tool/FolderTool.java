package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import java.util.Optional;

/**
 * A tool that reads the sandbox's current folder. A mistake the model can correct, such as a path that does not
 * exist, is answered in words; a folder that cannot be read is the host's fault and thrown.
 */
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public abstract class FolderTool {
	private final @NotNull Sandbox sandbox;

	/**
	 * The tool, as an agent's feature contributes it.
	 *
	 * @return the tool
	 */
	public final @NotNull Tool tool() {
		return new Tool(specification(), this::run);
	}

	/**
	 * What the model is told about the tool.
	 *
	 * @return the specification
	 */
	protected abstract @NotNull ToolSpecification specification();

	/**
	 * Runs the tool on the current folder.
	 *
	 * @param folder    the folder
	 * @param arguments the model's arguments
	 * @return the result the model reads
	 * @throws IOException when the folder cannot be read
	 */
	protected abstract @NotNull String run(@NotNull Path folder, @NotNull Arguments arguments) throws IOException;

	private String run(String json) {
		Optional<Path> folder = sandbox.folder();
		if (folder.isEmpty()) return "The knowledge folder is not filled yet.";

		try {
			return run(folder.get(), Arguments.read(json));
		} catch (IllegalArgumentException mistake) {
			return mistake.getMessage();
		} catch (IOException exception) {
			throw new UncheckedIOException("The knowledge folder " + folder.get() + " cannot be read", exception);
		}
	}
}
