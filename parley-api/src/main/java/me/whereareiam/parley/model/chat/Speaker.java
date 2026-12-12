package me.whereareiam.parley.model.chat;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * Someone who speaks in a chat: a member, or the agent itself.
 */
@Value
public class Speaker {
	/**
	 * The host's id of the speaker, which standing is kept under.
	 */
	@NotNull String id;

	/**
	 * The name the agent knows them by.
	 */
	@NotNull String name;
}
