package me.whereareiam.parley.feature.knowledge.source.git.model;

import lombok.Builder;
import lombok.ToString;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * A git repository at a branch or tag, as a source of a sandbox. Its text leaves the token out.
 */
@Value
@Builder
public class GitSettings {
	/**
	 * The source's folder in the sandbox.
	 */
	@NotNull String name;

	/**
	 * The repository's address.
	 */
	@NotNull String url;

	/**
	 * The branch or tag.
	 */
	@NotNull String ref;

	/**
	 * A token for a private repository, or {@code null} for a public one.
	 */
	@ToString.Exclude
	@Nullable String token;
}
