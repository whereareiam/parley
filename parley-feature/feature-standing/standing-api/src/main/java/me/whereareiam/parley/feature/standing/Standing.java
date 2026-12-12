package me.whereareiam.parley.feature.standing;

import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.model.chat.Speaker;
import org.jetbrains.annotations.NotNull;

/**
 * How an agent regards each member, and how a member's words change it.
 */
public interface Standing {
	/**
	 * How the agent regards a member now.
	 *
	 * @param speaker the member
	 * @return the stance
	 */
	@NotNull Stance stanceOf(@NotNull Speaker speaker);

	/**
	 * Changes how the agent regards a member, within the standing's bounds.
	 *
	 * @param speaker the member
	 * @param delta   the change; positive for kind or helpful words, negative for rude or hostile ones
	 * @return the stance after the change
	 */
	@NotNull Stance adjust(@NotNull Speaker speaker, int delta);
}
