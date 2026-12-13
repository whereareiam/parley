package me.whereareiam.parley.model;

import lombok.Builder;
import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Duration;

/**
 * One agent: who it is and which chain it asks.
 */
@Value
@Builder
public class AgentSettings {
	/**
	 * The agent's name, which it speaks under.
	 */
	@NotNull String name;

	/**
	 * The name of the chain it asks.
	 */
	@NotNull String chain;

	/**
	 * Who it is and how it answers, the start of every model's instructions.
	 */
	@NotNull String instructions;

	/**
	 * The most messages of its scope's history it sees; thirty when not given.
	 */
	@Builder.Default
	int historyLimit = 30;

	/**
	 * How old a message of its scope's history may be for it to see it, measured when it answers; {@code null}, the
	 * default, for any age. The history is then the messages of this span, still at most {@link #historyLimit}; the
	 * message it answers is always read.
	 */
	@Nullable Duration historyAge;

	/**
	 * The most times it may call tools before it must answer; six when not given.
	 */
	@Builder.Default
	int toolRounds = 6;

	/**
	 * The most tokens one of its answers may have, whatever the provider allows; 0, the default, for the provider's own.
	 */
	@Builder.Default
	int maxReply = 0;
}
