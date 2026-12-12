package me.whereareiam.parley.model.answer;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * A tool the model called while answering, so the host can act on it once the answer is there, such as by offering
 * buttons the model asked for.
 */
@Value
public class ToolUse {
	/**
	 * The tool's name.
	 */
	@NotNull String name;

	/**
	 * The model's arguments, a JSON object.
	 */
	@NotNull String arguments;

	/**
	 * What the tool answered.
	 */
	@NotNull String result;
}
