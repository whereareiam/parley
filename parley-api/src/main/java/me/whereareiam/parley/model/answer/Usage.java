package me.whereareiam.parley.model.answer;

import lombok.Builder;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * The tokens an answer took, over every request it made, tool rounds and the judges its features asked included, as the
 * providers counted them. Each token is in one count only, since providers price reading, reading from their cache,
 * keeping in it and writing differently. A count left out of the builder is zero.
 */
@Value
@Builder(toBuilder = true)
public class Usage {
	/**
	 * Tokens the models read, without those of the provider's cache.
	 */
	int input;

	/**
	 * Tokens the models read from the provider's cache, which cost a fraction of the others.
	 */
	int cacheRead;

	/**
	 * Tokens the models read and the provider kept in its cache for the next request.
	 */
	int cacheWritten;

	/**
	 * Tokens the models wrote.
	 */
	int output;

	/**
	 * No tokens.
	 *
	 * @return the usage
	 */
	public static @NotNull Usage none() {
		return builder().build();
	}

	/**
	 * This usage and another together.
	 *
	 * @param other the other usage
	 * @return their sum
	 */
	public @NotNull Usage plus(@NotNull Usage other) {
		return builder()
				.input(input + other.input)
				.cacheRead(cacheRead + other.cacheRead)
				.cacheWritten(cacheWritten + other.cacheWritten)
				.output(output + other.output)
				.build();
	}

	/**
	 * Every token, read and written, those of the provider's cache included.
	 *
	 * @return the total
	 */
	public int total() {
		return input + cacheRead + cacheWritten + output;
	}
}
