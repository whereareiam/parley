package me.whereareiam.parley.feature.memory.notes;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.memory.NoteStore;
import me.whereareiam.parley.feature.memory.model.Note;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotesFeatureTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), ANN, "hi");
	private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-12T12:00:00Z"), ZoneOffset.UTC);

	private final Map<String, List<Note>> notes = new HashMap<>();
	private final NotesFeature feature = new NotesFeature(new NoteStore() {
		@Override
		public List<Note> notes(String speakerId, int limit) {
			List<Note> kept = notes.getOrDefault(speakerId, List.of());

			return kept.subList(Math.max(0, kept.size() - limit), kept.size());
		}

		@Override
		public void add(String speakerId, Note note) {
			notes.computeIfAbsent(speakerId, id -> new ArrayList<>()).add(note);
		}
	}, CLOCK, 2, 20);

	@Test
	void theLatestNotes_AreReadWhenTheMemberTalks() {
		notes.put("1", new ArrayList<>(List.of(new Note("old", CLOCK.instant()), new Note("builds castles", CLOCK.instant()),
				new Note("learning Java", CLOCK.instant()))));

		Contribution contribution = feature.contribute(EXCHANGE);

		assertEquals("What you remember about Ann:\n- builds castles\n- learning Java", contribution.getInstructions().getFirst());
	}

	@Test
	void remember_KeepsAShortNote() {
		String result = feature.contribute(EXCHANGE).getTools().getFirst().getAction()
				.run(new TestArguments(Map.of("note", "  plays on the survival realm every evening  ")));

		assertTrue(result.startsWith("Remembered. Ann sees neither this nor what you wrote beside it"), result);
		assertEquals("plays on the surviva", notes.get("1").getFirst().getText());
		assertTrue(feature.contribute(EXCHANGE).getInstructions().getFirst().contains("plays on the surviva"));
	}

	@Test
	void anEmptyNote_IsAMistake() {
		assertThrows(ToolArgumentException.class,
				() -> feature.contribute(EXCHANGE).getTools().getFirst().getAction().run(new TestArguments(Map.of("note", " "))));
	}
}
