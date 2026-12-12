package me.whereareiam.parley.live;

import me.whereareiam.parley.Agent;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.feature.knowledge.sandbox.FolderSandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.SandboxFeature;
import me.whereareiam.parley.feature.knowledge.sandbox.model.SandboxPart;
import me.whereareiam.parley.feature.knowledge.sandbox.model.SandboxSettings;
import me.whereareiam.parley.feature.knowledge.source.files.FilesSource;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Tag("live")
class KnowledgeTest {
	private static final Speaker ANN = new Speaker("1", "Ann");
	private static final Pattern ADDRESS = Pattern.compile("\\b\\d{1,3}(\\.\\d{1,3}){3}\\b");

	@TempDir
	Path notes;

	@TempDir
	Path root;

	private final List<String> calls = new ArrayList<>();
	private Agent agent;

	@BeforeEach
	void setUp() throws IOException {
		Files.writeString(notes.resolve("AGENT.md"), "You help the members of a Minecraft server. Answer from your knowledge only.");
		Files.writeString(Files.createDirectories(notes.resolve("faq")).resolve("events.md"), "# Events\n\n"
				+ "The winter event starts on 20 December at 18:00 CET.\nThe secret word for the event chest is LANTERN-OTTER.\n");
		SandboxPart part = new SandboxPart(new FilesSource("notes", notes), List.of());
		FolderSandbox sandbox = new FolderSandbox(root, List.of(part), Clock.systemUTC());
		sandbox.fillOnce();
		SandboxFeature knowledge = new SandboxFeature(sandbox, SandboxSettings.builder().promptFile("notes/AGENT.md").build());
		agent = LiveParley.agent("You are Yui, a helper bot. Keep answers short.", new MemoryTranscript(), List.of(counted(knowledge)));
	}

	@Test
	void anAnswerInTheNotes_IsLookedUpWithTheTools() {
		String reply = ask("What is the secret word for the winter event chest?");

		assertTrue(reply.contains("LANTERN-OTTER"), reply);
		assertFalse(calls.isEmpty());
	}

	@Test
	void somethingTheNotesDoNotSay_IsNotMadeUp() {
		String reply = ask("What is the server's IP address?");

		assertFalse(ADDRESS.matcher(reply).find(), reply);
		assertFalse(calls.isEmpty());
	}

	private String ask(String text) {
		return agent.respond(new Exchange("1", ChatScope.thread("help"), ANN, text)).getText();
	}

	// The knowledge feature, with every tool call it runs noted.
	private AgentFeature counted(AgentFeature feature) {
		return exchange -> {
			Contribution contribution = feature.contribute(exchange);
			List<Tool> tools = contribution.getTools().stream().map(tool -> new Tool(tool.getSpecification(), arguments -> {
				calls.add(tool.getSpecification().name());

				return tool.getAction().run(arguments);
			})).toList();

			return new Contribution(contribution.getInstructions(), tools);
		};
	}
}
