package me.whereareiam.parley.common.agent;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.agent.tool.ToolSpecification;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.answer.ToolUse;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The tools of one answer, by name: what the model is told about them, and what runs when it calls one.
 */
final class Toolbox {
	private final Map<String, Tool> tools = new LinkedHashMap<>();

	/**
	 * Collects the tools the features contributed.
	 *
	 * @param contributions what the features added
	 * @throws IllegalStateException when two tools have the same name
	 */
	Toolbox(@NotNull List<Contribution> contributions) {
		for (Contribution contribution : contributions)
			for (Tool tool : contribution.getTools())
				if (tools.putIfAbsent(tool.getSpecification().name(), tool) != null) throw duplicate(tool);
	}

	private static IllegalStateException duplicate(Tool tool) {
		return new IllegalStateException("Two features contribute a tool named '" + tool.getSpecification().name() + "'");
	}

	/**
	 * What the model is told about the tools.
	 *
	 * @return the specifications, in the order they were contributed
	 */
	@NotNull List<ToolSpecification> specifications() {
		return tools.values().stream().map(Tool::getSpecification).toList();
	}

	/**
	 * Whether there are any tools.
	 *
	 * @return whether there are none
	 */
	boolean isEmpty() {
		return tools.isEmpty();
	}

	/**
	 * Runs a tool the model called.
	 *
	 * @param request the model's call
	 * @return the call and its result; for a tool that does not exist, a sentence saying so
	 */
	@NotNull ToolUse run(@NotNull ToolExecutionRequest request) {
		Tool tool = tools.get(request.name());
		String arguments = request.arguments() == null ? "{}" : request.arguments();

		String result = tool == null ? "There is no tool named '" + request.name() + "'." : run(tool, arguments);

		return new ToolUse(request.name(), arguments, result);
	}

	// A mistake in the arguments is the model's to correct, so it reads what is wrong.
	private static String run(Tool tool, String arguments) {
		try {
			return tool.getAction().run(JsonArguments.read(arguments));
		} catch (ToolArgumentException mistake) {
			return mistake.getMessage();
		}
	}
}
