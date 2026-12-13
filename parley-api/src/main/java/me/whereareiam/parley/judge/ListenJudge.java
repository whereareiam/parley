package me.whereareiam.parley.judge;

import me.whereareiam.parley.exception.ParleyException;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.judge.Judgement;
import org.jetbrains.annotations.NotNull;

/**
 * Decides whether a message is meant for an agent that only listens to a chat, before the agent answers it: its
 * judge reads the last lines of the message's scope and the message, and the message is meant for the agent when the
 * judge's probability reaches the threshold. A host asks it for messages that did not address the agent directly.
 */
public interface ListenJudge {
	/**
	 * Judges whether a message is meant for the agent. The call blocks until the judge answered, so the host calls it
	 * off its event thread.
	 *
	 * @param exchange the message, who wrote it and in which scope
	 * @return whether it is meant for the agent, the judge's probability and the tokens it took
	 * @throws ParleyException when the judge could not answer
	 */
	@NotNull Judgement judge(@NotNull Exchange exchange);
}
