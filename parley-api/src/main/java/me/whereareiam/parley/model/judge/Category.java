package me.whereareiam.parley.model.judge;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * A category a classifier can put a text into.
 */
@Value
public class Category {
	/**
	 * The word a classifier answers with for a text that falls into no category, which no category may be named.
	 */
	public static final String NONE = "none";

	private static final Pattern NAME = Pattern.compile("[a-z][a-z0-9_]*");

	/**
	 * The category's name, such as {@code spam}: lower case letters, digits and underscores.
	 */
	@NotNull String name;

	/**
	 * What falls into it and what does not, as the models are told.
	 */
	@NotNull String meaning;

	/**
	 * Creates a category.
	 *
	 * @param name    its name: lower case letters, digits and underscores, beginning with a letter
	 * @param meaning what falls into it and what does not
	 * @throws IllegalArgumentException when the name is written otherwise, or is {@value #NONE}
	 */
	public Category(@NotNull String name, @NotNull String meaning) {
		if (!NAME.matcher(name).matches() || NONE.equals(name))
			throw new IllegalArgumentException("A category cannot be named '" + name + "'");

		this.name = name;
		this.meaning = meaning;
	}
}
