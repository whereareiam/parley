package me.whereareiam.parley.provider.anthropic;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.type.Ending;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Optional;

/**
 * The Claude API's {@code stop_reason}, by its name on the wire, and the ending it is.
 */
@Getter
@RequiredArgsConstructor
enum StopReason {
	END_TURN("end_turn", Ending.ANSWERED),
	STOP_SEQUENCE("stop_sequence", Ending.ANSWERED),
	TOOL_USE("tool_use", Ending.ANSWERED),
	PAUSE_TURN("pause_turn", Ending.OTHER),
	MAX_TOKENS("max_tokens", Ending.CUT_OFF),
	MODEL_CONTEXT_WINDOW_EXCEEDED("model_context_window_exceeded", Ending.CUT_OFF),
	REFUSAL("refusal", Ending.REFUSED);

	/**
	 * Its name on the wire.
	 */
	private final @NotNull String wire;

	/**
	 * The ending it is.
	 */
	private final @NotNull Ending ending;

	/**
	 * @param wire a {@code stop_reason} as the API writes it
	 * @return the reason, empty for one the API added since
	 */
	static @NotNull Optional<StopReason> of(@NotNull String wire) {
		return Arrays.stream(values()).filter(reason -> reason.wire.equals(wire)).findFirst();
	}
}
