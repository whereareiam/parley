package me.whereareiam.parley.common.judge;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.Optional;
import java.util.regex.MatchResult;
import java.util.regex.Pattern;

/**
 * A chat model's answer to a yes-or-no question, by the word it ends with.
 */
@Getter
@RequiredArgsConstructor
enum Verdict {
	YES("yes", 1),
	NO("no", 0);

	private static final Pattern WORD = Pattern.compile("\\p{L}+");

	/**
	 * The word it is.
	 */
	private final @NotNull String word;

	/**
	 * How likely it makes a yes.
	 */
	private final double probability;

	/**
	 * Reads the last word of an answer, however it is written: with a dot, in capitals or in bold.
	 *
	 * @param answer what the model said
	 * @return the verdict, empty when the answer ends with neither
	 */
	static @NotNull Optional<Verdict> of(@NotNull String answer) {
		return WORD.matcher(answer).results()
				.map(MatchResult::group)
				.reduce((first, second) -> second)
				.flatMap(last -> Arrays.stream(values()).filter(verdict -> verdict.word.equalsIgnoreCase(last)).findFirst());
	}
}
