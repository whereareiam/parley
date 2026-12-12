package me.whereareiam.parley.live;

import me.whereareiam.parley.Agent;
import me.whereareiam.parley.feature.memory.NoteStore;
import me.whereareiam.parley.feature.memory.model.Note;
import me.whereareiam.parley.feature.memory.notes.NotesFeature;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("live")
class MemoryTest {
	private static final Speaker ANN = new Speaker("1", "Ann");

	@Test
	void somethingLastingAMemberSays_IsRememberedAndUsedInANewConversation() {
		List<Note> notes = new ArrayList<>();
		NoteStore store = new NoteStore() {
			@Override
			public List<Note> notes(String speakerId, int limit) {
				return List.copyOf(notes);
			}

			@Override
			public void add(String speakerId, Note note) {
				notes.add(note);
			}
		};
		NotesFeature memory = new NotesFeature(store, Clock.systemUTC(), 10, 200);
		String instructions = "You are Yui, a friendly Discord bot. Answer in one or two sentences.";

		LiveParley.agent(instructions, new MemoryTranscript(), List.of(memory))
				.respond(new Exchange("1", ChatScope.member("1"), ANN, "By the way, I'm learning Rust these days, it's so much fun!"));
		Agent later = LiveParley.agent(instructions, new MemoryTranscript(), List.of(memory));
		Exchange question = new Exchange("2", ChatScope.member("1"), ANN, "Which language am I learning, do you remember?");
		String reply = later.respond(question).getText();

		assertFalse(notes.isEmpty());
		assertTrue(reply.toLowerCase(Locale.ROOT).contains("rust"), reply);
	}
}
