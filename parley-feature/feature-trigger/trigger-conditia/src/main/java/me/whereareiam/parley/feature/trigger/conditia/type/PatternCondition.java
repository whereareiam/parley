package me.whereareiam.parley.feature.trigger.conditia.type;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.parley.feature.trigger.model.Heard;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

/**
 * {@code pattern: "(?i)\\bbot\\b.*\\?"}: holds when the message contains a match of the regular expression.
 */
public final class PatternCondition implements ConditionType.Single<Heard, PatternCondition.Settings> {
	@Override
	public @NotNull String name() {
		return "pattern";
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
		return Outcome.when(settings.getPattern().matcher(subject.getText()).find());
	}

	/**
	 * The settings of {@code pattern}.
	 */
	@Getter
	public static final class Settings {
		private final @NotNull Pattern pattern;

		/**
		 * @param pattern the regular expression
		 * @throws java.util.regex.PatternSyntaxException when it is not one
		 */
		@JsonCreator
		public Settings(@JsonProperty("pattern") @NotNull String pattern) {
			this.pattern = Pattern.compile(pattern);
		}
	}
}
