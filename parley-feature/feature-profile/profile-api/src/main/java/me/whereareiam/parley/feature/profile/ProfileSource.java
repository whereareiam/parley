package me.whereareiam.parley.feature.profile;

import me.whereareiam.parley.feature.profile.model.Profile;
import me.whereareiam.parley.model.chat.Exchange;
import org.jetbrains.annotations.NotNull;

import java.util.Optional;

/**
 * The facts a host keeps about members, implemented by the host. It answers only about the member who wrote a message
 * and those the message names, so an agent cannot look up anyone it likes.
 */
public interface ProfileSource {
	/**
	 * The facts about a member of a message.
	 *
	 * @param exchange the message being answered
	 * @param who      {@code speaker} for its author, or the name of a member it mentions
	 * @return the profile, or empty when the message has no such member
	 */
	@NotNull Optional<Profile> profile(@NotNull Exchange exchange, @NotNull String who);
}
