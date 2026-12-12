package me.whereareiam.parley.type;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Why a model of a chain could not answer. The kind decides whether the whole provider or only the model is skipped,
 * and for how long.
 */
@Getter
@RequiredArgsConstructor
public enum FailureKind {
	/**
	 * The provider did not answer or failed on its side: a timeout, a refused connection or a 5xx status.
	 */
	DOWN(true, false),
	/**
	 * The model's rate limit was reached.
	 */
	RATE_LIMITED(false, false),
	/**
	 * The provider's balance, credit or tokens ran out.
	 */
	OUT_OF_BALANCE(true, false),
	/**
	 * The provider refused the key. It stays skipped until the chain is built again.
	 */
	BAD_KEY(true, true),
	/**
	 * The provider does not know the model. It stays skipped until the chain is built again.
	 */
	MISSING_MODEL(false, true),
	/**
	 * The provider refused the request itself as malformed. No other model is tried, since the request is at fault.
	 */
	BAD_REQUEST(false, false);

	/**
	 * Whether the whole provider is skipped, rather than only the model.
	 */
	private final boolean providerWide;

	/**
	 * Whether it is skipped until the chain is built again, rather than for a while.
	 */
	private final boolean lasting;
}
