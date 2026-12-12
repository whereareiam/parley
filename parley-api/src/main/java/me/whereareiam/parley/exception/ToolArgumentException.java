package me.whereareiam.parley.exception;

import org.jetbrains.annotations.NotNull;

/**
 * A model called a tool with arguments the tool cannot use, such as a missing one or a path that does not exist.
 * Parley answers the message to the model, which may try again; it is no fault of the host.
 */
public final class ToolArgumentException extends RuntimeException {
	/**
	 * Creates the exception.
	 *
	 * @param message what is wrong, in words the model reads, such as {@code delta must be a whole number}
	 */
	public ToolArgumentException(@NotNull String message) {
		super(message);
	}
}
