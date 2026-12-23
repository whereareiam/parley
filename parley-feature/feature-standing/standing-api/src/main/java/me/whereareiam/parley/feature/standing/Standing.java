package me.whereareiam.parley.feature.standing;

import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.model.chat.Speaker;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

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

	/**
	 * Accepts a member's apology, which ends the agent's grudge against them as far as the standing allows.
	 *
	 * @param speaker the member
	 * @return the stance after it, or empty when nothing changed: there is no grudge an apology ends, or the agent forgave the
	 * 		member too recently
	 */
	@NotNull Optional<Stance> forgive(@NotNull Speaker speaker);
}
