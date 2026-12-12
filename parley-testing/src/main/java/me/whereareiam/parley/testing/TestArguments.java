package me.whereareiam.parley.testing;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;

/**
 * Arguments of a tool call written in a test as a map, read as Parley reads a model's: a missing or wrongly typed one
 * throws a {@link ToolArgumentException}.
 *
 * <pre>{@code
 * tool.getAction().run(new TestArguments(Map.of("delta", -3, "reason", "rude")));
 * }</pre>
 */
@RequiredArgsConstructor
public final class TestArguments implements Tool.Arguments {
	private final @NotNull Map<String, Object> values;

	@Override
	public @NotNull String text(@NotNull String name) {
		return optionalText(name).orElseThrow(() -> new ToolArgumentException(name + " is needed."));
	}

	@Override
	public @NotNull Optional<String> optionalText(@NotNull String name) {
		Object value = values.get(name);
		if (value == null) return Optional.empty();
		if (!(value instanceof String text)) throw new ToolArgumentException(name + " must be a text.");

		return Optional.of(text);
	}

	@Override
	public int whole(@NotNull String name) {
		return optionalWhole(name).orElseThrow(() -> new ToolArgumentException(name + " is needed."));
	}

	@Override
	public @NotNull OptionalInt optionalWhole(@NotNull String name) {
		Object value = values.get(name);
		if (value == null) return OptionalInt.empty();
		if (!(value instanceof Integer number)) throw new ToolArgumentException(name + " must be a whole number.");

		return OptionalInt.of(number);
	}

	@Override
	public @NotNull List<String> texts(@NotNull String name) {
		Object value = values.get(name);
		if (!(value instanceof List<?> list) || !list.stream().allMatch(String.class::isInstance))
			throw new ToolArgumentException(name + " must be a list of texts.");

		return list.stream().map(String.class::cast).toList();
	}
}
