package me.whereareiam.parley.type;

import dev.langchain4j.data.message.AiMessage;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.function.Predicate;

/**
 * A kind of content a model's last message held.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public enum ContentKind {
	/**
	 * Words.
	 */
	TEXT(message -> message.text() != null && !message.text().isBlank()),
	/**
	 * Its thinking, where the provider returns it.
	 */
	THINKING(message -> message.thinking() != null && !message.thinking().isBlank()),
	/**
	 * Calls of tools.
	 */
	TOOL_CALLS(AiMessage::hasToolExecutionRequests);

	private final Predicate<AiMessage> held;

	/**
	 * Whether a message holds this kind of content.
	 *
	 * @param message the message
	 * @return whether it does
	 */
	public boolean isIn(@NotNull AiMessage message) {
		return held.test(message);
	}
}
