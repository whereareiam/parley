package me.whereareiam.parley.feature.knowledge.sandbox.model;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * How agents read a sandbox.
 */
@Value
@Builder
public class SandboxSettings {
	/**
	 * Glob patterns, relative to the sandbox, of files put into the agent's instructions whole, such as
	 * {@code notes/AGENT.md}; none when not given.
	 */
	@Singular
	@NotNull List<String> promptFiles;

	/**
	 * The most characters the prompt files may add together; 60 000 when not given.
	 */
	@Builder.Default
	int promptCharacters = 60_000;

	/**
	 * The most lines one search returns; 40 when not given.
	 */
	@Builder.Default
	int searchResults = 40;

	/**
	 * The most lines one read returns; 400 when not given.
	 */
	@Builder.Default
	int readLines = 400;
}
