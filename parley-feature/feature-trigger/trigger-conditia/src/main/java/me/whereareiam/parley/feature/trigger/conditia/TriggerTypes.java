package me.whereareiam.parley.feature.trigger.conditia;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.ConditionType;
import me.whereareiam.parley.feature.trigger.conditia.type.MentionCondition;
import me.whereareiam.parley.feature.trigger.conditia.type.PatternCondition;
import me.whereareiam.parley.feature.trigger.conditia.type.QuietCondition;
import me.whereareiam.parley.feature.trigger.conditia.type.ReplyCondition;
import me.whereareiam.parley.feature.trigger.conditia.type.WordsCondition;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Parley's trigger conditions, for a host to register in its scope: {@code words}, {@code pattern},
 * {@code mention}, {@code reply} and {@code quiet}. Conditia's own {@code chance} goes with them.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TriggerTypes {
	/**
	 * Every trigger condition.
	 *
	 * @return the types
	 */
	public static @NotNull List<ConditionType<?>> all() {
		return List.of(new WordsCondition(), new PatternCondition(), new MentionCondition(), new ReplyCondition(), new QuietCondition());
	}
}
