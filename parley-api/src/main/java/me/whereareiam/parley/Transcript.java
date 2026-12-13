package me.whereareiam.parley;

import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Utterance;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Where an agent's history comes from, implemented by the host. A host whose chat keeps its own history, such as a
 * Discord channel, reads it from there and records nothing; one whose scope has no such place, such as one member
 * across channels, keeps it itself.
 */
public interface Transcript {
	/**
	 * The latest utterances of a message's scope before it, oldest first, each with when it was written. The agent
	 * leaves out those older than its {@code historyAge} itself.
	 *
	 * @param exchange the message being answered
	 * @param limit    the most utterances to return
	 * @return the utterances, at most {@code limit}
	 */
	@NotNull List<Utterance> recent(@NotNull Exchange exchange, int limit);

	/**
	 * Records an utterance of a scope: the message an agent answered, then its reply. Does nothing unless the host
	 * keeps the history itself.
	 *
	 * @param scope     the scope
	 * @param utterance the utterance
	 */
	default void record(@NotNull ChatScope scope, @NotNull Utterance utterance) {
	}
}
