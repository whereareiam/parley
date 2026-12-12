package me.whereareiam.parley.model.chat;

import lombok.Value;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * An agent's answer to a message.
 */
@Value
public class Reply {
	/**
	 * The answer.
	 */
	@NotNull String text;

	/**
	 * The model of the chain that wrote it.
	 */
	@NotNull ModelReference model;

	/**
	 * The tools the model called while answering, in order.
	 */
	@NotNull List<ToolUse> tools;

	/**
	 * Creates an answer.
	 *
	 * @param text  the answer
	 * @param model the model that wrote it
	 * @param tools the tools the model called while answering, in order
	 */
	public Reply(@NotNull String text, @NotNull ModelReference model, @NotNull List<ToolUse> tools) {
		this.text = text;
		this.model = model;
		this.tools = List.copyOf(tools);
	}
}
