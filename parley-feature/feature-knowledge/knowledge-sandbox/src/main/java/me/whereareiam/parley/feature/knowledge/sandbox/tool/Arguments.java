package me.whereareiam.parley.feature.knowledge.sandbox.tool;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

/**
 * A tool call's arguments, read from the JSON object the model wrote.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
final class Arguments {
	private static final ObjectMapper JSON = new ObjectMapper();

	private final JsonNode node;

	/**
	 * Reads the arguments.
	 *
	 * @param json the JSON object
	 * @return the arguments
	 * @throws IllegalArgumentException when the text is not JSON
	 */
	static @NotNull Arguments read(@NotNull String json) {
		try {
			return new Arguments(JSON.readTree(json));
		} catch (JsonProcessingException exception) {
			throw new IllegalArgumentException("The arguments are not JSON: " + exception.getOriginalMessage(), exception);
		}
	}

	/**
	 * A text argument.
	 *
	 * @param name     the argument's name
	 * @param fallback the value when it is missing
	 * @return the value
	 */
	@NotNull String text(@NotNull String name, @NotNull String fallback) {
		JsonNode value = node.path(name);

		return value.isTextual() ? value.asText() : fallback;
	}

	/**
	 * A whole-number argument.
	 *
	 * @param name     the argument's name
	 * @param fallback the value when it is missing or not a whole number
	 * @return the value
	 */
	int number(@NotNull String name, int fallback) {
		JsonNode value = node.path(name);

		return value.canConvertToInt() ? value.intValue() : fallback;
	}
}
