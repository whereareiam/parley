package me.whereareiam.parley.feature.knowledge.sandbox;

import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.model.SandboxSettings;
import me.whereareiam.parley.feature.knowledge.sandbox.tool.ListFiles;
import me.whereareiam.parley.feature.knowledge.sandbox.tool.ReadFile;
import me.whereareiam.parley.feature.knowledge.sandbox.tool.SearchFiles;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Knowledge as a feature of an agent: its sandbox's prompt files go into its instructions, and it gets tools to list,
 * search and read the rest of the sandbox. Nothing outside the sandbox is reachable.
 */
public final class SandboxFeature implements AgentFeature {
	/**
	 * Told to the model about its knowledge.
	 */
	static final String KNOWLEDGE = "You have a folder of knowledge. Look things up with list_files, search_files and "
			+ "read_file before you answer a question it may cover, and say so when it does not cover something; "
			+ "never make up what it says.";

	/**
	 * Told to the model while the sandbox was never filled.
	 */
	static final String NOT_READY = "Your folder of knowledge is not ready yet; say so if a question needs it.";

	private final Sandbox sandbox;
	private final PromptFiles promptFiles;
	private final List<Tool> tools;

	/**
	 * Creates the feature.
	 *
	 * @param sandbox  the sandbox the agent reads
	 * @param settings how it reads it
	 */
	public SandboxFeature(@NotNull Sandbox sandbox, @NotNull SandboxSettings settings) {
		this.sandbox = sandbox;
		this.promptFiles = new PromptFiles(settings.getPromptFiles(), settings.getPromptCharacters());
		this.tools = List.of(new ListFiles(sandbox).tool(), new SearchFiles(sandbox, settings.getSearchResults()).tool(),
				new ReadFile(sandbox, settings.getReadLines()).tool());
	}

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Optional<Path> folder = sandbox.folder();
		if (folder.isEmpty()) return new Contribution(List.of(NOT_READY), List.of());

		List<String> instructions = new ArrayList<>();
		instructions.add(KNOWLEDGE);
		promptFiles.read(folder.get()).ifPresent(instructions::add);

		return new Contribution(instructions, tools);
	}
}
