package me.whereareiam.parley.feature.profile.model;

import lombok.Value;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * What a host knows about a member, as the model reads it.
 */
@Value
public class Profile {
	/**
	 * The member's name.
	 */
	@NotNull String name;

	/**
	 * The facts by what they are, in order, such as {@code languages: Russian (primary), English}.
	 */
	@NotNull Map<String, String> facts;

	/**
	 * Creates a profile.
	 *
	 * @param name  the member's name
	 * @param facts the facts by what they are, in order
	 */
	public Profile(@NotNull String name, @NotNull Map<String, String> facts) {
		this.name = name;
		this.facts = Collections.unmodifiableMap(new LinkedHashMap<>(facts));
	}
}
