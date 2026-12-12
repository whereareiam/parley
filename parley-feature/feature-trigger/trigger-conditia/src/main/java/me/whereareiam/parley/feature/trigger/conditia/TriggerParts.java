package me.whereareiam.parley.feature.trigger.conditia;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.conditia.model.Part;
import me.whereareiam.parley.feature.trigger.model.Heard;

/**
 * The part a host's trigger place supplies: {@code heard}, the message an agent heard. A host adds its own parts
 * beside it, such as who wrote the message, so its own conditions apply too.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class TriggerParts {
	/**
	 * The message an agent heard.
	 */
	public static final Part<Heard> HEARD = Part.of("heard", Heard.class);
}
