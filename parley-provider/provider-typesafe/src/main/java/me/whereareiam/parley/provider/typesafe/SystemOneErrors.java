package me.whereareiam.parley.provider.typesafe;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * Reads what TypeSafe wrote in an error's body: {@code {"detail": "..."}} for a refused request, and a list of
 * validation errors, each with its {@code msg}, for 422.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class SystemOneErrors {
	private static final ObjectMapper JSON = new ObjectMapper();

	/**
	 * The words of an error's body.
	 *
	 * @param body the body
	 * @return its detail, its validation errors joined, or the body itself when it holds neither
	 */
	static @NotNull String detail(@NotNull String body) {
		JsonNode error;
		try {
			error = JSON.readTree(body);
		} catch (JsonProcessingException exception) {
			return body;
		}

		if (error == null) return body;

		JsonNode detail = error.isArray() ? error : error.get("detail");
		if (detail == null) return body;
		if (detail.isTextual()) return detail.asText();
		if (!detail.isArray()) return detail.toString();

		List<String> messages = new ArrayList<>();
		detail.forEach(item -> messages.add(item.hasNonNull("msg") ? item.get("msg").asText() : item.toString()));

		return String.join("; ", messages);
	}
}
