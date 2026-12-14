package me.whereareiam.parley.type;

/**
 * Why a model stopped writing its answer, as its provider says it.
 */
public enum Ending {
	/**
	 * It finished, or stopped at a stop sequence or to call a tool.
	 */
	ANSWERED,
	/**
	 * It reached the most tokens the request allowed, its thinking included where the provider counts it.
	 */
	CUT_OFF,
	/**
	 * It refused to answer, or the provider's content filter stopped it.
	 */
	REFUSED,
	/**
	 * Any other reason the provider gives.
	 */
	OTHER
}
