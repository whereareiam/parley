package me.whereareiam.parley.feature.memory.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.time.Instant;

/**
 * Something an agent remembers about a member.
 */
@Value
public class Note {
	/**
	 * What it remembers, in a few words.
	 */
	@NotNull String text;

	/**
	 * When it noted it.
	 */
	@NotNull Instant at;
}
