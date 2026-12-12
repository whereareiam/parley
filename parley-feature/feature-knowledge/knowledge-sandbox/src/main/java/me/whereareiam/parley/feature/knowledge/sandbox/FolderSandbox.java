package me.whereareiam.parley.feature.knowledge.sandbox;

import lombok.extern.slf4j.Slf4j;
import me.whereareiam.parley.feature.knowledge.Sandbox;
import me.whereareiam.parley.feature.knowledge.sandbox.model.SandboxPart;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Clock;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Stream;

/**
 * A sandbox in a folder of the host's: each filling is a folder {@code filled-<millis>} beside the earlier ones, with
 * a folder per source, pruned to the files its part includes, and the newest complete one is what agents read, also
 * after a restart. Older fillings are
 * removed once a new one is complete.
 */
@Slf4j
public final class FolderSandbox implements Sandbox {
	private static final String FILLED = "filled-";
	private static final String FILLING = "filling-";

	private final Path root;
	private final List<SandboxPart> parts;
	private final Clock clock;
	private final AtomicReference<Path> current = new AtomicReference<>();

	/**
	 * Opens a sandbox and finds its newest filling.
	 *
	 * @param root    the sandbox's folder, made when missing
	 * @param parts   where its files come from, and which it keeps
	 * @param clock   the clock fillings are named by
	 * @throws IOException when the folder cannot be made or read
	 */
	public FolderSandbox(@NotNull Path root, @NotNull List<SandboxPart> parts, @NotNull Clock clock) throws IOException {
		this.root = Files.createDirectories(root);
		this.parts = List.copyOf(parts);
		this.clock = clock;
		current.set(fillings().findFirst().orElse(null));
	}

	@Override
	public @NotNull Optional<Path> folder() {
		return Optional.ofNullable(current.get());
	}

	@Override
	public @NotNull Optional<Instant> filledAt() {
		return folder().map(folder -> Instant.ofEpochMilli(millis(folder)));
	}

	@Override
	public synchronized void refresh() throws IOException {
		long millis = clock.millis();
		Path filling = root.resolve(FILLING + millis);
		try {
			for (SandboxPart part : parts) {
				Path folder = Files.createDirectories(filling.resolve(part.getSource().name()));
				part.getSource().fill(folder);
				Pruning.prune(folder, part.getInclude());
			}
		} catch (IOException exception) {
			delete(filling);
			throw exception;
		}

		Path filled = Files.move(filling, root.resolve(FILLED + millis), StandardCopyOption.ATOMIC_MOVE);
		Path previous = current.getAndSet(filled);
		log.info("The sandbox {} was filled from {} sources", root, parts.size());

		try (Stream<Path> older = fillings().filter(folder -> !folder.equals(filled))) {
			for (Path folder : (Iterable<Path>) older::iterator)
				delete(folder);
		}
		if (previous != null && Files.exists(previous))
			delete(previous);
	}

	/**
	 * Fills the sandbox when it was never filled.
	 *
	 * @throws IOException when a source cannot be read or the folder cannot be written
	 */
	public void fillOnce() throws IOException {
		if (current.get() == null)
			refresh();
	}

	private Stream<Path> fillings() throws IOException {
		try (Stream<Path> children = Files.list(root)) {
			return children.filter(child -> child.getFileName().toString().matches(FILLED + "\\d+") && Files.isDirectory(child))
					.sorted(Comparator.comparingLong(FolderSandbox::millis).reversed())
					.toList()
					.stream();
		}
	}

	private static long millis(Path folder) {
		return Long.parseLong(folder.getFileName().toString().substring(FILLED.length()));
	}

	private static void delete(Path folder) throws IOException {
		if (!Files.exists(folder)) return;

		try (Stream<Path> paths = Files.walk(folder)) {
			for (Path path : (Iterable<Path>) paths.sorted(Comparator.reverseOrder())::iterator)
				Files.delete(path);
		}
	}
}
