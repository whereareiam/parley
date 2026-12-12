package me.whereareiam.parley.feature.trigger.conditia.type;

import me.whereareiam.conditia.ConditionType;
import me.whereareiam.conditia.model.NoSettings;
import me.whereareiam.conditia.result.Outcome;
import me.whereareiam.parley.feature.trigger.model.Heard;
import org.jetbrains.annotations.NotNull;

/**
 * {@code reply:}: holds when the message replies to a message of the agent.
 */
public final class ReplyCondition implements ConditionType.Single<Heard, NoSettings> {
	@Override
	public @NotNull String name() {
		return "reply";
	}

	@Override
	public @NotNull Class<Heard> subject() {
		return Heard.class;
	}

	@Override
	public @NotNull Class<NoSettings> settings() {
		return NoSettings.class;
	}

	@Override
	public @NotNull Outcome holds(@NotNull Heard subject, @NotNull NoSettings settings) {
		return Outcome.when(subject.isReply());
	}
}
