package me.whereareiam.parley.exception;

import org.jetbrains.annotations.NotNull;

/**
 * An agent or a judge could not answer. The host tells the member so, in its own words, or stays silent.
 */
public abstract class ParleyException extends RuntimeException {
	/**
	 * Creates the exception.
	 *
	 * @param message what went wrong
	 */
	protected ParleyException(@NotNull String message) {
		super(message);
	}
}
