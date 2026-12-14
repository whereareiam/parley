package me.whereareiam.parley.model.answer;

import lombok.Value;
import me.whereareiam.parley.type.ContentKind;
import me.whereareiam.parley.type.Ending;
import org.jetbrains.annotations.NotNull;

import java.util.EnumSet;
import java.util.Set;

/**
 * How a model's last message of an answer ended: why it stopped, and which kinds of content it held, so a host can
 * tell an answer cut off while thinking from a refusal or a finished one.
 */
@Value
public class Finish {
	/**
	 * Why it stopped.
	 */
	@NotNull Ending ending;

	/**
	 * The kinds of content its last message held; empty when it held none.
	 */
	@NotNull Set<ContentKind> content;

	/**
	 * Creates a finish.
	 *
	 * @param ending  why it stopped
	 * @param content the kinds of content its last message held
	 */
	public Finish(@NotNull Ending ending, @NotNull Set<ContentKind> content) {
		this.ending = ending;
		this.content = content.isEmpty() ? Set.of() : Set.copyOf(EnumSet.copyOf(content));
	}
}
