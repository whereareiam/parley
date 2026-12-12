package me.whereareiam.parley.model.answer;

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
	 * The tokens the answer took.
	 */
	@NotNull Usage usage;

	/**
	 * Creates an answer.
	 *
	 * @param text  the answer
	 * @param model the model that wrote it
	 * @param tools the tools the model called while answering, in order
	 * @param usage the tokens the answer took
	 */
	public Reply(@NotNull String text, @NotNull ModelReference model, @NotNull List<ToolUse> tools, @NotNull Usage usage) {
		this.text = text;
		this.model = model;
		this.tools = List.copyOf(tools);
		this.usage = usage;
	}
}
