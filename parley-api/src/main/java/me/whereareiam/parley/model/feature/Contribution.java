package me.whereareiam.parley.model.feature;

import lombok.Value;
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
	 * Creates a contribution.
	 *
	 * @param instructions paragraphs added to the agent's instructions, in order
	 * @param tools        tools the model may call while answering
	 */
	public Contribution(@NotNull List<String> instructions, @NotNull List<Tool> tools) {
		this.instructions = List.copyOf(instructions);
		this.tools = List.copyOf(tools);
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
