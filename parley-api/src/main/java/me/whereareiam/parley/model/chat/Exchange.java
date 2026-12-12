package me.whereareiam.parley.model.chat;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * A message an agent is asked to answer.
 */
@Value
public class Exchange {
	/**
	 * Whose history it belongs to.
	 */
	@NotNull ChatScope scope;

	/**
	 * Who wrote it.
	 */
	@NotNull Speaker speaker;

	/**
	 * What they wrote.
	 */
	@NotNull String text;
}
