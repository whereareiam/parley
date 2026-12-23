package me.whereareiam.parley.feature.memory.notes;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.memory.NoteStore;
import me.whereareiam.parley.feature.memory.model.Note;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Memory as a feature of an agent: it reads its latest notes about the member it answers, and keeps a new one with the
 * tool {@code remember} when it learns something lasting about them.
 */
@RequiredArgsConstructor
public final class NotesFeature implements AgentFeature {
	/**
	 * The tool's name, as the model sees it.
	 */
	static final String TOOL = "remember";

	private final @NotNull NoteStore store;
	private final @NotNull Clock clock;
	private final int shown;
	private final int length;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Speaker speaker = exchange.getSpeaker();
		List<String> instructions = new ArrayList<>();
		List<Note> notes = store.notes(speaker.getId(), shown);
		if (!notes.isEmpty())
			instructions.add("What you remember about " + speaker.getName() + ":\n"
					+ notes.stream().map(note -> "- " + note.getText()).collect(Collectors.joining("\n")));
		instructions.add("When you learn something lasting about " + speaker.getName() + " that would help you later, such as what "
				+ "they like, build or are learning, call " + TOOL + " once with a short note. Never note passwords, secrets or "
				+ "private details such as addresses or health.");

		Tool remember = Tool.named(TOOL)
				.describedAs("Keeps a short note about the person you are answering, for later conversations.")
				.text("note", "A few words, at most " + length + " characters")
				.action(arguments -> remember(speaker, arguments.text("note").strip()));

		return new Contribution(instructions, List.of(remember));
	}

	private String remember(Speaker speaker, String note) {
		if (note.isEmpty()) throw new ToolArgumentException("note must not be empty.");

		store.add(speaker.getId(), new Note(note.length() > length ? note.substring(0, length) : note, clock.instant()));

		return "Remembered. " + speaker.getName() + " sees neither this nor what you wrote beside it: write your whole answer now, "
				+ "without mentioning the note.";
	}
}
