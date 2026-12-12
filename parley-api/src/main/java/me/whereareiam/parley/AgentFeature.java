package me.whereareiam.parley;

import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.feature.Contribution;
import org.jetbrains.annotations.NotNull;

/**
 * Something an agent has besides its chain, such as standing or knowledge: before each answer it adds instructions
 * and tools for that one message.
 */
public interface AgentFeature {
	/**
	 * What the feature adds to the answer of a message.
	 *
	 * @param exchange the message being answered
	 * @return the instructions and tools for this answer
	 */
	@NotNull Contribution contribute(@NotNull Exchange exchange);
}
