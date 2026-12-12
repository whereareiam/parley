package me.whereareiam.parley.model.chat;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * A message an agent is asked to answer.
 */
@Value
public class Exchange {
	/**
	 * The host's id of the message, which its scope's history comes before.
	 */
	@NotNull String id;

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
