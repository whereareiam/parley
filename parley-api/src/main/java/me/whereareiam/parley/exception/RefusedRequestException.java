package me.whereareiam.parley.exception;

import lombok.Getter;
import me.whereareiam.parley.model.provider.Failure;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;

/**
 * A model refused the request as malformed. No other model is asked, since the request itself is at fault.
 */
@Getter
public final class RefusedRequestException extends ParleyException {
	/**
	 * The model that refused it.
	 */
	private final @NotNull ModelReference model;

	/**
	 * The provider's words for it.
	 */
	private final @NotNull Failure failure;

	/**
	 * Creates the exception.
	 *
	 * @param model   the model that refused the request
	 * @param failure the provider's words for it
	 */
	public RefusedRequestException(@NotNull ModelReference model, @NotNull Failure failure) {
		super(model + " refused the request: " + failure.getDetail());
		this.model = model;
		this.failure = failure;
	}
}
