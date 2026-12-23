package me.whereareiam.parley.feature.standing;

import me.whereareiam.parley.feature.standing.model.Regard;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * Where an agent's regard for members is kept, implemented by the host, such as in its database.
 */
public interface StandingStore {
	/**
	 * What is kept of a member.
	 *
	 * @param speakerId the member's id
	 * @return the regard, or empty for a member never seen
	 */
	@NotNull Optional<Regard> regard(@NotNull String speakerId);

	/**
	 * Keeps the regard for a member, in place of the one before.
	 *
	 * @param speakerId the member's id
	 * @param regard    the regard
	 */
	void save(@NotNull String speakerId, @NotNull Regard regard);
}
