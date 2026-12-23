package me.whereareiam.parley.feature.standing.points;

/**
 * What an apology of a member would do now.
 */
enum Apology {
	/**
	 * Nothing of its own: there is no grudge it ends, so it counts as kind words.
	 */
	NOTHING_TO_FORGIVE,
	/**
	 * It can be accepted, which ends the grudge.
	 */
	ACCEPTABLE,
	/**
	 * There is a grudge, but the agent forgave the member too recently to do so again.
	 */
	TOO_SOON
}
