package me.whereareiam.parley.feature.standing;

import org.jetbrains.annotations.NotNull;

/**
 * Where members' points are kept, implemented by the host, such as in its database.
 */
public interface StandingStore {
	/**
	 * A member's points.
	 *
	 * @param speakerId the member's id
	 * @return the points, 0 for a member never seen
	 */
	int points(@NotNull String speakerId);

	/**
	 * Keeps a member's points.
	 *
	 * @param speakerId the member's id
	 * @param points    the points
	 */
	void save(@NotNull String speakerId, int points);
}
