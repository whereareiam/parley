package me.whereareiam.parley;

import me.whereareiam.parley.exception.ChainExhaustedException;
import me.whereareiam.parley.exception.RefusedRequestException;
import me.whereareiam.parley.model.answer.Reply;
import me.whereareiam.parley.model.chat.Exchange;
import org.jetbrains.annotations.NotNull;

/**
 * An agent in a chat: it answers a message with the history of its scope, what its features contribute, and the
 * models of its chain. The host decides when it is asked; the agent decides nothing about the chat itself.
 */
public interface Agent {
	/**
	 * The agent's name, as its settings give it.
	 *
	 * @return the name
	 */
	@NotNull String name();

	/**
	 * Answers a message. The call blocks until a model of the chain answered, so the host calls it off its event
	 * thread.
	 *
	 * @param exchange the message, who wrote it and in which scope
	 * @return the reply and the model that wrote it
	 * @throws ChainExhaustedException  when no model of the chain could answer
	 * @throws RefusedRequestException when a model refused the request as malformed
	 */
	@NotNull Reply respond(@NotNull Exchange exchange);
}
