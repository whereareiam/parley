package me.whereareiam.parley.feature.trigger.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * A message an agent heard in a chat, as its triggers judge it: what it says, whether it addresses the agent, and how
 * quiet the chat was before it.
 */
@Value
public class Heard {
	/**
	 * The message's text, as written.
	 */
	@NotNull String text;

	/**
	 * Whether it mentions the agent.
	 */
	boolean mention;

	/**
	 * Whether it replies to a message of the agent.
	 */
	boolean reply;

	/**
	 * How long the chat was quiet before it, or {@code null} when the host does not know.
	 */
	@Nullable Duration quiet;
}
