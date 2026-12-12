package me.whereareiam.parley.feature.knowledge;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.Optional;

/**
 * An agent's prepared folder of knowledge, filled from its sources. Agents read only the folder; it changes only when
 * the host refreshes it.
 */
public interface Sandbox {
	/**
	 * The folder an agent reads now.
	 *
	 * @return the folder, or empty while the sandbox was never filled
	 */
	@NotNull Optional<Path> folder();

	/**
	 * When the folder an agent reads was filled.
	 *
	 * @return the time, or empty while the sandbox was never filled
	 */
	@NotNull Optional<Instant> filledAt();

	/**
	 * Fills the sandbox anew from its sources. Agents keep reading the old folder until the new one is complete; if a
	 * source fails, the old folder stays.
	 *
	 * @throws IOException when a source cannot be read or the folder cannot be written
	 */
	void refresh() throws IOException;
}
