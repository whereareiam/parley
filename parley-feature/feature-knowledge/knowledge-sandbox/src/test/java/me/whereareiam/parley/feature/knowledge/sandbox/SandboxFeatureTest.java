package me.whereareiam.parley.feature.knowledge.sandbox;

import me.whereareiam.parley.feature.knowledge.sandbox.model.SandboxSettings;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SandboxFeatureTest {
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.thread("7"), new Speaker("1", "Ann"), "how do I build it?");

	@TempDir
	Path root;

	@Test
	void aFilledSandbox_GivesItsPromptFilesAndTheTools() throws IOException {
		Map<String, String> notes = Map.of("AGENT.md", "Answer in short steps.", "faq.md", "...");
		FolderSandbox sandbox = new FolderSandbox(root, List.of(TextSource.part("notes", notes)), Clock.systemUTC());
		sandbox.refresh();

		SandboxSettings settings = SandboxSettings.builder().promptFile("notes/AGENT.md").build();
		Contribution contribution = new SandboxFeature(sandbox, settings).contribute(EXCHANGE);

		assertEquals(List.of(SandboxFeature.KNOWLEDGE, "# notes/AGENT.md\n\nAnswer in short steps."), contribution.getInstructions());
		assertEquals(List.of("list_files", "search_files", "read_file"),
				contribution.getTools().stream().map(tool -> tool.getSpecification().name()).toList());
	}

	@Test
	void aSandboxNeverFilled_OffersNoTools() throws IOException {
		FolderSandbox sandbox = new FolderSandbox(root, List.of(), Clock.systemUTC());

		Contribution contribution = new SandboxFeature(sandbox, SandboxSettings.builder().build()).contribute(EXCHANGE);

		assertTrue(contribution.getTools().isEmpty());
		assertEquals(List.of(SandboxFeature.NOT_READY), contribution.getInstructions());
	}
}
