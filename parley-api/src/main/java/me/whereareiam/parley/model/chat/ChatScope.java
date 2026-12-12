package me.whereareiam.parley.model.chat;

import lombok.Value;
import me.whereareiam.parley.type.ScopeKind;
import org.jetbrains.annotations.NotNull;

/**
 * Whose history an agent sees for a message: a channel, a member or a thread, named by the host's id for it.
 */
@Value
public class ChatScope {
	/**
	 * The kind of scope.
	 */
	@NotNull ScopeKind kind;

	/**
	 * The host's id of the channel, member or thread.
	 */
	@NotNull String id;

	/**
	 * A channel's shared history.
	 *
	 * @param id the channel's id
	 * @return the scope
	 */
	public static @NotNull ChatScope channel(@NotNull String id) {
		return new ChatScope(ScopeKind.CHANNEL, id);
	}

	/**
	 * One member's own history with the agent.
	 *
	 * @param id the member's id
	 * @return the scope
	 */
	public static @NotNull ChatScope member(@NotNull String id) {
		return new ChatScope(ScopeKind.MEMBER, id);
	}

	/**
	 * A thread's history.
	 *
	 * @param id the thread's id
	 * @return the scope
	 */
	public static @NotNull ChatScope thread(@NotNull String id) {
		return new ChatScope(ScopeKind.THREAD, id);
	}
}
