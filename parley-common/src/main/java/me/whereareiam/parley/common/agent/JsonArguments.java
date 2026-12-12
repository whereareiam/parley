package me.whereareiam.parley.common.agent;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * A tool call's arguments, read from the JSON object the model wrote: the one place Parley parses them.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class JsonArguments implements Tool.Arguments {
	private static final ObjectMapper JSON = new ObjectMapper();

	private final JsonNode node;

	/**
	 * Reads the arguments.
	 *
	 * @param json the JSON object the model wrote
	 * @return the arguments
	 * @throws ToolArgumentException when it is not a JSON object
	 */
	static @NotNull JsonArguments read(@NotNull String json) {
		JsonNode node;
		try {
			node = JSON.readTree(json.isBlank() ? "{}" : json);
		} catch (JsonProcessingException exception) {
			throw new ToolArgumentException("The arguments are not JSON: " + exception.getOriginalMessage());
		}
		if (!node.isObject()) throw new ToolArgumentException("The arguments must be a JSON object.");

		return new JsonArguments(node);
	}

	@Override
	public @NotNull String text(@NotNull String name) {
		return optionalText(name).orElseThrow(() -> new ToolArgumentException(name + " is needed."));
	}

	@Override
	public @NotNull Optional<String> optionalText(@NotNull String name) {
		JsonNode value = node.get(name);
		if (value == null || value.isNull()) return Optional.empty();
		if (!value.isTextual()) throw new ToolArgumentException(name + " must be a text.");

		return Optional.of(value.asText());
	}

	@Override
	public int whole(@NotNull String name) {
		return optionalWhole(name).orElseThrow(() -> new ToolArgumentException(name + " is needed."));
	}

	@Override
	public @NotNull OptionalInt optionalWhole(@NotNull String name) {
		JsonNode value = node.get(name);
		if (value == null || value.isNull()) return OptionalInt.empty();
		if (!value.canConvertToInt() || value.isTextual() || value.isFloatingPointNumber() && value.asDouble() % 1 != 0)
			throw new ToolArgumentException(name + " must be a whole number.");

		return OptionalInt.of(value.asInt());
	}

	@Override
	public @NotNull List<String> texts(@NotNull String name) {
		JsonNode value = node.get(name);
		if (value == null || !value.isArray()) throw new ToolArgumentException(name + " must be a list of texts.");

		List<String> texts = new ArrayList<>();
		for (JsonNode item : value) {
			if (!item.isTextual()) throw new ToolArgumentException(name + " must be a list of texts.");
			texts.add(item.asText());
		}

		return texts;
	}
}
