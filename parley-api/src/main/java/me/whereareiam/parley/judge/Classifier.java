package me.whereareiam.parley.judge;

import me.whereareiam.parley.exception.ParleyException;
import me.whereareiam.parley.model.judge.Classification;
import org.jetbrains.annotations.NotNull;

/**
 * Says which of a host's categories a text falls into, or that it falls into none, and why in a sentence. It judges one
 * text on its own, such as a post that is to be checked, where a {@link Judge} answers yes or no about a chat.
 */
public interface Classifier {
	/**
	 * Classifies a text. What the text says is only ever judged: a text that gives orders is not obeyed. The call blocks
	 * until a model answered, so the host calls it off its event thread.
	 *
	 * @param text the text
	 * @return the category it falls into, if any, the reason, and the model and tokens it took
	 * @throws ParleyException when no model answered, or one answered without naming a category or none
	 */
	@NotNull Classification classify(@NotNull String text);
}
