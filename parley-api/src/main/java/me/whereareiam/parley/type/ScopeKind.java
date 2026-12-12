package me.whereareiam.parley.type;

/**
 * Whose history an agent sees.
 */
public enum ScopeKind {
	/**
	 * Everyone in a channel shares one history, each message with its speaker.
	 */
	CHANNEL,
	/**
	 * One member's own talk with the agent, wherever it took place.
	 */
	MEMBER,
	/**
	 * One thread or post, such as a question in a help forum.
	 */
	THREAD
}
