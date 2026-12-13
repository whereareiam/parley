package me.whereareiam.parley.model.judge;

import lombok.Value;
import me.whereareiam.parley.model.answer.Usage;
import org.jetbrains.annotations.NotNull;

/**
 * A judge's answer to a yes-or-no question.
 */
@Value
public class Estimate {
	/**
	 * How likely the answer is yes, from 0 to 1.
	 */
	double probability;

	/**
	 * The tokens the judge took, as its provider counted them.
	 */
	@NotNull Usage usage;
}
