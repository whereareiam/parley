package me.whereareiam.parley.model.judge;

import lombok.Builder;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * How a listening agent's messages are judged: by which judge, with which question, how many earlier lines it reads,
 * and how likely a message must be meant for the agent before it answers.
 */
@Value
@Builder
public class ListenSettings {
	/**
	 * The name of the judge.
	 */
	@NotNull String judge;

	/**
	 * The yes-or-no question the judge answers about the last message, naming the agent the way its chat does, such
	 * as "Is the last message meant for Yui: addressed to her by name, a reply to her, or someone continuing their
	 * conversation with her? Not when people only talk to each other or about her."
	 */
	@NotNull String question;

	/**
	 * How likely a message must be meant for the agent, from 0 to 1, for it to answer; 0.5 when not given.
	 */
	@Builder.Default
	double threshold = 0.5;

	/**
	 * How many lines of the scope's history before the message the judge reads; eight when not given.
	 */
	@Builder.Default
	int lines = 8;
}
