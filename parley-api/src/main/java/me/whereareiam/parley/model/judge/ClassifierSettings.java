package me.whereareiam.parley.model.judge;

import lombok.Builder;
import lombok.Singular;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * How a classifier judges: which chain it asks, what it is told about the texts, and the categories it chooses from.
 */
@Value
@Builder
public class ClassifierSettings {
	/**
	 * The name of the chain whose models are asked.
	 */
	@NotNull String chain;

	/**
	 * What the texts are and what to mind when judging them, such as "Posts of a Minecraft network's forum, in English or
	 * Russian. Talk about fighting within the game harms nobody."
	 */
	@NotNull String instructions;

	/**
	 * The categories, the gravest first: a text that falls into several gets the first of them.
	 */
	@Singular
	@NotNull List<Category> categories;
}
