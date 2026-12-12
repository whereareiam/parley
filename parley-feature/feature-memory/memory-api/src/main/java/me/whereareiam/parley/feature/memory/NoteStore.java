package me.whereareiam.parley.feature.memory;

import me.whereareiam.parley.feature.memory.model.Note;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Where an agent's notes about members are kept, implemented by the host, such as in its database.
 */
public interface NoteStore {
	/**
	 * A member's latest notes, oldest first.
	 *
	 * @param speakerId the member's id
	 * @param limit     the most notes to return
	 * @return the notes, at most {@code limit}
	 */
	@NotNull List<Note> notes(@NotNull String speakerId, int limit);

	/**
	 * Keeps a note about a member.
	 *
	 * @param speakerId the member's id
	 * @param note      the note
	 */
	void add(@NotNull String speakerId, @NotNull Note note);
}
