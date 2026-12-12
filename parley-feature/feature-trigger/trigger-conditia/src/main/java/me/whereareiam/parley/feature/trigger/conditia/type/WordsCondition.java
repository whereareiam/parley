package me.whereareiam.parley.feature.trigger.conditia.type;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.parley.feature.trigger.model.Heard;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.regex.Pattern;

/**
 * {@code words: [yui, юи]}: holds when the message names one of the words as a word of its own, in any case.
 */
public final class WordsCondition implements ConditionType.Single<Heard, WordsCondition.Settings> {
	@Override
	public @NotNull String name() {
		return "words";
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
		return Outcome.when(settings.getPatterns().stream().anyMatch(pattern -> pattern.matcher(subject.getText()).find()));
	}

	/**
	 * The settings of {@code words}.
	 */
	@Getter
	public static final class Settings {
		private final @NotNull List<Pattern> patterns;

		/**
		 * @param words the words, each matched as a word of its own
		 */
		@JsonCreator
		public Settings(@JsonProperty("words") @NotNull List<String> words) {
			this.patterns = words.stream()
					.map(word -> Pattern.compile("(?iu)(?<![\\p{L}\\p{N}])" + Pattern.quote(word) + "(?![\\p{L}\\p{N}])"))
					.toList();
		}
	}
}
