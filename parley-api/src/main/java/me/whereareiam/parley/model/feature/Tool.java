package me.whereareiam.parley.model.feature;

import dev.langchain4j.agent.tool.ToolSpecification;
import lombok.Value;
import org.jetbrains.annotations.NotNull;

/**
 * A tool a model may call while answering: what the model is told about it, and what runs when it calls it.
 */
@Value
public class Tool {
	/**
	 * The tool's name, description and parameters, as the model sees them.
	 */
	@NotNull ToolSpecification specification;

	/**
	 * What runs when the model calls it.
	 */
	@NotNull Action action;

	/**
	 * What runs when a model calls a tool.
	 */
	@FunctionalInterface
	public interface Action {
		/**
		 * Runs the tool. A problem the model can correct, such as a path outside the sandbox, is answered as text; an
		 * exception means a fault of the host or the feature.
		 *
		 * @param arguments the model's arguments, a JSON object
		 * @return the result the model reads
		 */
		@NotNull String run(@NotNull String arguments);
	}
}
