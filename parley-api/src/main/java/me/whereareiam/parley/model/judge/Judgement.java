package me.whereareiam.parley.model.judge;

import lombok.Value;
import me.whereareiam.parley.model.answer.Usage;
import org.jetbrains.annotations.NotNull;

/**
 * Whether a message is meant for a listening agent, as its listen judge decided.
 */
@Value
public class Judgement {
	/**
	 * Whether the message is meant for the agent: the probability reached the threshold.
	 */
	boolean meant;

	/**
	 * How likely the judge held it that the message is meant for the agent, from 0 to 1.
	 */
	double probability;

	/**
	 * The tokens the judge took, as its provider counted them.
	 */
	@NotNull Usage usage;
}
