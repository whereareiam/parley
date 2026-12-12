package me.whereareiam.parley.model.chat;

import lombok.Value;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;

/**
 * An agent's answer to a message.
 */
@Value
public class Reply {
	/**
	 * The answer.
	 */
	@NotNull String text;

	/**
	 * The model of the chain that wrote it.
	 */
	@NotNull ModelReference model;
}
