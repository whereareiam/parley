package me.whereareiam.parley.judge;

import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.model.judge.Estimate;
import org.jetbrains.annotations.NotNull;

/**
 * Answers a yes-or-no question about a scene of a chat with how likely the answer is yes, far more cheaply than an agent
 * answers the chat. A hosted model such as TypeSafe's Jev is one, and so is a chat model asked for yes or no.
 */
public interface Judge {
	/**
	 * Estimates how likely a question's answer is yes. The call blocks until the judge answered, so the host calls it
	 * off its event thread.
	 *
	 * @param scene    the chat as plain text, such as its last lines
	 * @param question the question about it
	 * @return the probability of yes and the tokens it took
	 * @throws JudgeFailedException when the judge could not answer
	 */
	@NotNull Estimate estimate(@NotNull String scene, @NotNull String question);
}
