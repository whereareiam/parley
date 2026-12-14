package me.whereareiam.parley.model.provider;

import lombok.Builder;
import lombok.Singular;
import lombok.ToString;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;
import java.util.List;

/**
 * One provider: an account at an API of some protocol, reached at an address with a key. Its text leaves the key out.
 */
@Value
@Builder
public class ProviderSettings {
	/**
	 * The provider's name, which chains write before a model.
	 */
	@NotNull String name;

	/**
	 * The name of its {@link me.whereareiam.parley.ProviderProtocol}, such as {@code anthropic} or {@code openai}.
	 */
	@NotNull String protocol;

	/**
	 * The API's address, or {@code null} for the protocol's own.
	 */
	@Nullable String url;

	/**
	 * The API key.
	 */
	@ToString.Exclude
	@NotNull String key;

	/**
	 * How long one answer may take; two minutes when not given.
	 */
	@Builder.Default
	@NotNull Duration timeout = Duration.ofMinutes(2);

	/**
	 * The most tokens one answer may have; 4096 when not given.
	 */
	@Builder.Default
	int maxTokens = 4096;

	/**
	 * How many tokens a model may think before it answers, where its protocol lets it, on top of the most tokens of its
	 * answer; 0, when not given, for no thinking.
	 */
	@Builder.Default
	int thinking = 0;

	/**
	 * Words in an error's body, in lower case, that mean the balance ran out, besides the protocol's own.
	 */
	@Singular
	@NotNull List<String> balanceMarkers;
}
