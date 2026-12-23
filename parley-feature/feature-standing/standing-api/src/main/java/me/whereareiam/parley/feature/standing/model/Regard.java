package me.whereareiam.parley.feature.standing.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.time.Instant;

/**
 * What a standing keeps of a member between their messages.
 */
@Value
public class Regard {
	/**
	 * The member's points.
	 */
	int points;

	/**
	 * When the member had these points; a grudge fades from then on.
	 */
	@NotNull Instant since;

	/**
	 * When the agent last accepted an apology of the member, or {@code null} when it never did.
	 */
	@Nullable Instant forgivenAt;
}
