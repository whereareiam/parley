package me.whereareiam.parley.model.chat;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;

/**
 * One message of a history.
 */
@Value
public class Utterance {
	/**
	 * Who wrote it.
	 */
	@NotNull Speaker speaker;

	/**
	 * What they wrote.
	 */
	@NotNull String text;

	/**
	 * Whether the agent wrote it, so the model reads it as its own words.
	 */
	boolean fromAgent;

	/**
	 * When it was written, which an agent's {@code historyAge} is measured against.
	 */
	@NotNull Instant at;

	/**
	 * A message a member wrote.
	 *
	 * @param speaker the member
	 * @param text    the message
	 * @param at      when they wrote it
	 * @return the utterance
	 */
	public static @NotNull Utterance member(@NotNull Speaker speaker, @NotNull String text, @NotNull Instant at) {
		return new Utterance(speaker, text, false, at);
	}

	/**
	 * A message the agent wrote.
	 *
	 * @param agent the agent as a speaker
	 * @param text  the message
	 * @param at    when it wrote it
	 * @return the utterance
	 */
	public static @NotNull Utterance agent(@NotNull Speaker agent, @NotNull String text, @NotNull Instant at) {
		return new Utterance(agent, text, true, at);
	}
}
