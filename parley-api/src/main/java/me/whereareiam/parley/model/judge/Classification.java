package me.whereareiam.parley.model.judge;

import lombok.Value;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * What a classifier found about a text.
 */
@Value
public class Classification {
	/**
	 * The category the text falls into; {@code null} when it falls into none.
	 */
	@Nullable Category category;

	/**
	 * Why, in a sentence of the model's own.
	 */
	@NotNull String reason;

	/**
	 * The model that judged it.
	 */
	@NotNull ModelReference model;

	/**
	 * The tokens it took, as the model's provider counted them.
	 */
	@NotNull Usage usage;
}
