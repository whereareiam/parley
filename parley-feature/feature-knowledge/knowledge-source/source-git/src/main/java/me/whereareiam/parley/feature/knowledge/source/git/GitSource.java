package me.whereareiam.parley.feature.knowledge.source.git;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.feature.knowledge.KnowledgeSource;
import me.whereareiam.parley.feature.knowledge.source.git.model.GitSettings;
import org.eclipse.jgit.api.CloneCommand;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.stream.Stream;

/**
 * A git repository at a branch or tag, cloned without history into the sandbox; its {@code .git} is removed again, so
 * only the files remain.
 */
@RequiredArgsConstructor
public final class GitSource implements KnowledgeSource {
	private final @NotNull GitSettings settings;

	@Override
	public @NotNull String name() {
		return settings.getName();
	}

	@Override
	public void fill(@NotNull Path folder) throws IOException {
		CloneCommand command = Git.cloneRepository()
				.setURI(settings.getUrl())
				.setBranch(settings.getRef())
				.setDepth(1)
				.setDirectory(folder.toFile());
		if (settings.getToken() != null)
			command.setCredentialsProvider(new UsernamePasswordCredentialsProvider("token", settings.getToken()));

		try (Git ignored = command.call()) {
			// The clone is complete once the command returns; the repository is closed again at once.
		} catch (GitAPIException exception) {
			throw new IOException("The repository " + settings.getUrl() + " at " + settings.getRef() + " cannot be cloned", exception);
		}

		delete(folder.resolve(".git"));
	}

	private static void delete(Path folder) throws IOException {
		try (Stream<Path> paths = Files.walk(folder)) {
			for (Path path : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator)
				Files.delete(path);
		}
	}
}
