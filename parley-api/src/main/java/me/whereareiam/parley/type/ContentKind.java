package me.whereareiam.parley.type;

/**
 * A kind of content a model's last message held.
 */
public enum ContentKind {
	/**
	 * Words.
	 */
	TEXT,
	/**
	 * Its thinking, where the provider returns it.
	 */
	THINKING,
	/**
	 * Calls of tools.
	 */
	TOOL_CALLS
}
