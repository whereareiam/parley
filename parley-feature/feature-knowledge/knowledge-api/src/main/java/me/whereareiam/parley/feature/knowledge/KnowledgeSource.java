package me.whereareiam.parley.feature.knowledge;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Where part of a sandbox comes from, such as a git repository at a ref or a folder of notes. It is read only when
 * the sandbox is filled, never while an agent answers.
 */
public interface KnowledgeSource {
	/**
	 * The source's name, which is its folder in the sandbox.
	 *
	 * @return the name, a valid folder name
	 */
	@NotNull String name();

	/**
	 * Fills a folder with the source's files.
	 *
	 * @param folder the empty folder to fill
	 * @throws IOException when the source cannot be read or the files cannot be written
	 */
	void fill(@NotNull Path folder) throws IOException;
}
