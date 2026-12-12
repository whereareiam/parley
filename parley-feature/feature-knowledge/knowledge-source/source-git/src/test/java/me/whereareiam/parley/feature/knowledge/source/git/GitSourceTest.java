package me.whereareiam.parley.feature.knowledge.source.git;

import me.whereareiam.parley.feature.knowledge.source.git.model.GitSettings;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

class GitSourceTest {
	@TempDir
	Path repository;

	@TempDir
	Path folder;

	@Test
	void theRepositoryAtItsRef_FillsTheFolderWithItsFilesAndNoHistory() throws IOException, GitAPIException {
		commit("docs/guide.md", "README.md");
		GitSource source = new GitSource(GitSettings.builder().name("repo").url(repository.toUri().toString()).ref("dev").build());

		source.fill(folder);

		assertEquals(List.of("README.md", "docs/guide.md"), files());
		assertFalse(Files.exists(folder.resolve(".git")));
	}

	@Test
	void aRefThatDoesNotExist_FailsTheFilling() throws IOException, GitAPIException {
		commit("README.md");
		GitSource source = new GitSource(GitSettings.builder().name("repo").url(repository.toUri().toString()).ref("release").build());

		assertThrows(IOException.class, () -> source.fill(folder));
	}

	private void commit(String... paths) throws IOException, GitAPIException {
		try (Git git = Git.init().setInitialBranch("dev").setDirectory(repository.toFile()).call()) {
			for (String path : paths) {
				Path file = repository.resolve(path);
				Files.createDirectories(file.getParent());
				Files.writeString(file, path);
			}
			git.add().addFilepattern(".").call();
			git.commit().setMessage("files").setAuthor("Test", "test@example.test").setCommitter("Test", "test@example.test")
					.setSign(false).call();
		}
	}

	private List<String> files() throws IOException {
		try (Stream<Path> files = Files.walk(folder)) {
			return files.filter(Files::isRegularFile)
					.map(file -> folder.relativize(file).toString().replace('\\', '/'))
					.sorted()
					.toList();
		}
	}
}
