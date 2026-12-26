package me.whereareiam.parley.model.provider;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Value;
import me.whereareiam.parley.type.Effort;
import org.jetbrains.annotations.NotNull;

/**
 * How far a model of a chain thinks before it answers. Which efforts a model takes differs by model, so each model of a
 * chain has its own.
 */
@Value
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class Thinking {
	/**
	 * The room for thinking when none is given, in tokens.
	 */
	public static final int DEFAULT_ROOM = 4096;

	/**
	 * How much work the model puts into an answer.
	 */
	@NotNull Effort effort;

	/**
	 * The tokens a request allows on top of the answer's most, so thinking does not cut the answer short; 0 without
	 * thinking.
	 */
	int room;

	/**
	 * As far as the model thinks by itself, with the default room.
	 *
	 * @return the thinking
	 */
	public static @NotNull Thinking modelDefault() {
		return of(Effort.MODEL_DEFAULT);
	}

	/**
	 * No thinking.
	 *
	 * @return the thinking
	 */
	public static @NotNull Thinking off() {
		return of(Effort.OFF);
	}

	/**
	 * An effort with the default room.
	 *
	 * @param effort how much work the model puts into an answer
	 * @return the thinking
	 */
	public static @NotNull Thinking of(@NotNull Effort effort) {
		return of(effort, DEFAULT_ROOM);
	}

	/**
	 * An effort with room of its own.
	 *
	 * @param effort how much work the model puts into an answer
	 * @param room   the tokens allowed on top of the answer's most; not used when the effort is off
	 * @return the thinking
	 * @throws IllegalArgumentException when the room is negative
	 */
	public static @NotNull Thinking of(@NotNull Effort effort, int room) {
		if (room < 0) throw new IllegalArgumentException("The room for thinking is " + room + ", but cannot be negative");

		return new Thinking(effort, effort == Effort.OFF ? 0 : room);
	}
}
