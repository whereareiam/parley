package me.whereareiam.parley.model.answer;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * The tokens an answer took, over every request it made, tool rounds included, as the providers counted them.
 */
@Value
public class Usage {
	/**
	 * Tokens the models read.
	 */
	int input;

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
		return new Usage(0, 0);
	}

	/**
	 * This usage and another together.
	 *
	 * @param other the other usage
	 * @return their sum
	 */
	public @NotNull Usage plus(@NotNull Usage other) {
		return new Usage(input + other.input, output + other.output);
	}

	/**
	 * Every token, read and written.
	 *
	 * @return the total
	 */
	public int total() {
		return input + output;
	}
}
