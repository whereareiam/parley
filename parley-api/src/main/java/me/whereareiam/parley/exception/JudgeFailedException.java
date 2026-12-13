package me.whereareiam.parley.exception;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;

/**
 * A judge could not answer: its provider failed or refused the request, or its model answered neither yes nor no.
 */
@Getter
public final class JudgeFailedException extends ParleyException {
	/**
	 * The judge, as its settings write it: a model such as {@code typesafe/jev-latest}, or a chain's model.
	 */
	private final @NotNull String judge;

	/**
	 * What went wrong, in the provider's words where it gave some.
	 */
	private final @NotNull String detail;

	/**
	 * Creates the exception.
	 *
	 * @param judge  the judge
	 * @param detail what went wrong
	 */
	public JudgeFailedException(@NotNull String judge, @NotNull String detail) {
		super(judge + " could not judge: " + detail);
		this.judge = judge;
		this.detail = detail;
	}
}
