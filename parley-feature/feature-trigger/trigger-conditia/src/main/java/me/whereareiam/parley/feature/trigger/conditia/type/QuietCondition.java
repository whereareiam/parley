package me.whereareiam.parley.feature.trigger.conditia.type;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.parley.feature.trigger.model.Heard;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * {@code quiet: 10m}: holds when the chat was quiet at least that long before the message. A chat whose quiet the
 * host does not know does not count as quiet.
 */
public final class QuietCondition implements ConditionType.Single<Heard, QuietCondition.Settings> {
	@Override
	public @NotNull String name() {
		return "quiet";
	}

	@Override
	public @NotNull Class<Heard> subject() {
		return Heard.class;
	}

	@Override
	public @NotNull Class<Settings> settings() {
		return Settings.class;
	}

	@Override
	public @NotNull Outcome holds(@NotNull Heard subject, @NotNull Settings settings) {
		return Outcome.when(subject.getQuiet() != null && subject.getQuiet().compareTo(settings.getAtLeast()) >= 0);
	}

	/**
	 * The settings of {@code quiet}.
	 */
	@Getter
	public static final class Settings {
		private static final Pattern SPAN = Pattern.compile("(\\d+)([smhd])");

		private final @NotNull Duration atLeast;

		/**
		 * @param atLeast the span, written such as {@code 30s}, {@code 10m}, {@code 2h} or {@code 1h30m}
		 * @throws IllegalArgumentException when it is not written so
		 */
		@JsonCreator
		public Settings(@JsonProperty("at-least") @NotNull String atLeast) {
			this.atLeast = span(atLeast);
		}

		private static Duration span(String written) {
			Matcher matcher = SPAN.matcher(written.strip());
			Duration span = Duration.ZERO;
			int end = 0;
			while (matcher.find() && matcher.start() == end) {
				span = span.plus(Unit.of(matcher.group(2).charAt(0)).getLength().multipliedBy(Long.parseLong(matcher.group(1))));
				end = matcher.end();
			}
			if (end == 0 || end != written.strip().length())
				throw new IllegalArgumentException("'" + written + "' is not a span such as 10m");

			return span;
		}

		/**
		 * A unit of a written span, by its letter.
		 */
		@Getter
		@RequiredArgsConstructor
		private enum Unit {
			SECOND('s', Duration.ofSeconds(1)),
			MINUTE('m', Duration.ofMinutes(1)),
			HOUR('h', Duration.ofHours(1)),
			DAY('d', Duration.ofDays(1));

			private final char letter;
			private final Duration length;

			static Unit of(char letter) {
				for (Unit unit : values()) if (unit.letter == letter) return unit;

				throw new IllegalArgumentException("'" + letter + "' is no unit of a span");
			}
		}
	}
}
