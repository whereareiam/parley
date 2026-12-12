package me.whereareiam.parley.feature.chance;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.random.RandomGenerator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * Chance as a feature of an agent: {@code roll} throws dice written as {@code 2d6}, {@code d20} or {@code 3d6+2}, and
 * {@code pick} chooses one of a list, so games in chat are fair rather than made up by the model.
 */
@RequiredArgsConstructor
public final class ChanceFeature implements AgentFeature {
	private static final Pattern DICE = Pattern.compile("(\\d{0,3})d(\\d{1,4})([+-]\\d{1,4})?");
	private static final int MOST_DICE = 100;

	private final @NotNull RandomGenerator random;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Tool roll = Tool.named("roll")
				.describedAs("Throws dice, for games: never make up a roll, call this.")
				.text("dice", "The dice, such as 2d6, d20 or 3d6+2")
				.action(arguments -> roll(arguments.text("dice").strip().toLowerCase()));
		Tool pick = Tool.named("pick")
				.describedAs("Chooses one of several options at random, when someone asks you to decide by chance.")
				.texts("options", "The options to choose from")
				.action(arguments -> pick(arguments.texts("options")));

		return new Contribution(List.of(), List.of(roll, pick));
	}

	/**
	 * Throws dice.
	 *
	 * @param dice the dice, such as {@code 2d6+1}
	 * @return the total and each die
	 * @throws ToolArgumentException when they are not written as dice, or are more than a hundred
	 */
	@NotNull String roll(@NotNull String dice) {
		Matcher matcher = DICE.matcher(dice);
		if (!matcher.matches()) throw new ToolArgumentException("'" + dice + "' is not written as dice, such as 2d6 or d20.");

		int count = matcher.group(1).isEmpty() ? 1 : Integer.parseInt(matcher.group(1));
		int sides = Integer.parseInt(matcher.group(2));
		int bonus = matcher.group(3) == null ? 0 : Integer.parseInt(matcher.group(3));
		if (count < 1 || count > MOST_DICE || sides < 2)
			throw new ToolArgumentException("Roll 1 to " + MOST_DICE + " dice of 2 or more sides.");

		List<Integer> rolls = IntStream.range(0, count).map(die -> random.nextInt(1, sides + 1)).boxed().toList();
		int total = rolls.stream().mapToInt(Integer::intValue).sum() + bonus;
		String each = rolls.stream().map(String::valueOf).collect(Collectors.joining(" + "));

		return total + " (" + each + (bonus == 0 ? "" : (bonus > 0 ? " + " : " - ") + Math.abs(bonus)) + ")";
	}

	private String pick(List<String> options) {
		if (options.isEmpty()) throw new ToolArgumentException("options must not be empty.");

		return options.get(random.nextInt(options.size()));
	}
}
