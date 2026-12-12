package me.whereareiam.parley.model.chat;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * A text file attached to a message, such as a crash log, which the model reads after the message.
 */
@Value
public class Attachment {
	/**
	 * The file's name.
	 */
	@NotNull String name;

	/**
	 * Its text.
	 */
	@NotNull String text;
}
