package me.whereareiam.parley.model.feature;

import lombok.Value;
import me.whereareiam.parley.model.answer.Usage;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * What a feature adds to the answer of one message.
 */
@Value
public class Contribution {
	/**
	 * Paragraphs added to the agent's instructions, in order.
	 */
	@NotNull List<String> instructions;

	/**
	 * Tools the model may call while answering.
	 */
	@NotNull List<Tool> tools;

	/**
	 * The tokens the feature took to make it, such as those of a judge it asked; they count towards the answer's.
	 */
	@NotNull Usage usage;

	/**
	 * Creates a contribution that took no tokens.
	 *
	 * @param instructions paragraphs added to the agent's instructions, in order
	 * @param tools        tools the model may call while answering
	 */
	public Contribution(@NotNull List<String> instructions, @NotNull List<Tool> tools) {
		this(instructions, tools, Usage.none());
	}

	/**
	 * Creates a contribution.
	 *
	 * @param instructions paragraphs added to the agent's instructions, in order
	 * @param tools        tools the model may call while answering
	 * @param usage        the tokens the feature took to make it
	 */
	public Contribution(@NotNull List<String> instructions, @NotNull List<Tool> tools, @NotNull Usage usage) {
		this.instructions = List.copyOf(instructions);
		this.tools = List.copyOf(tools);
		this.usage = usage;
	}

	/**
	 * A contribution that adds nothing.
	 *
	 * @return the contribution
	 */
	public static @NotNull Contribution none() {
		return new Contribution(List.of(), List.of());
	}
}
