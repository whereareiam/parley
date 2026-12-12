package me.whereareiam.parley.feature.knowledge.sandbox.model;

import lombok.Value;
import me.whereareiam.parley.feature.knowledge.KnowledgeSource;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * One source of a sandbox, and the files of it the sandbox keeps.
 */
@Value
public class SandboxPart {
	/**
	 * Where the files come from.
	 */
	@NotNull KnowledgeSource source;

	/**
	 * Glob patterns of the files to keep, relative to the source's folder, as
	 * {@link java.nio.file.FileSystem#getPathMatcher(String)} reads them; every file when there are none.
	 */
	@NotNull List<String> include;

	/**
	 * Creates a part.
	 *
	 * @param source  where the files come from
	 * @param include glob patterns of the files to keep; every file when there are none
	 */
	public SandboxPart(@NotNull KnowledgeSource source, @NotNull List<String> include) {
		this.source = source;
		this.include = List.copyOf(include);
	}
}
