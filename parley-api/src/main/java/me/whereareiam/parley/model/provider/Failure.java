package me.whereareiam.parley.model.provider;

import lombok.Value;
import me.whereareiam.parley.type.FailureKind;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * Why a model could not answer.
 */
@Value
public class Failure {
	/**
	 * What went wrong.
	 */
	@NotNull FailureKind kind;

	/**
	 * The provider's words for it.
	 */
	@NotNull String detail;

	/**
	 * How long the provider asked to wait, or {@code null} when it named no time.
	 */
	@Nullable Duration retryAfter;

	/**
	 * A failure without a time to wait.
	 *
	 * @param kind   what went wrong
	 * @param detail the provider's words for it
	 * @return the failure
	 */
	public static @NotNull Failure of(@NotNull FailureKind kind, @NotNull String detail) {
		return new Failure(kind, detail, null);
	}
}
