package me.whereareiam.parley.exception;

import lombok.Getter;
import me.whereareiam.parley.model.provider.Failure;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * No model of a chain could answer: each failed now or was skipped after an earlier failure.
 */
@Getter
public final class ChainExhaustedException extends ParleyException {
	/**
	 * The chain's name.
	 */
	private final @NotNull String chain;

	/**
	 * The models that were asked and why each failed, in the chain's order.
	 */
	private final @NotNull Map<ModelReference, Failure> failures;

	/**
	 * The models that were not asked, since an earlier failure still skips them.
	 */
	private final @NotNull List<ModelReference> skipped;

	/**
	 * Creates the exception.
	 *
	 * @param chain    the chain's name
	 * @param failures the models asked and their failures, in order
	 * @param skipped  the models skipped
	 */
	public ChainExhaustedException(@NotNull String chain, @NotNull Map<ModelReference, Failure> failures,
			@NotNull List<ModelReference> skipped) {
		super("No model of the chain '" + chain + "' could answer; failed: " + describe(failures) + "; skipped: " + skipped);
		this.chain = chain;
		this.failures = Collections.unmodifiableMap(new LinkedHashMap<>(failures));
		this.skipped = List.copyOf(skipped);
	}

	private static String describe(Map<ModelReference, Failure> failures) {
		return failures.entrySet().stream()
				.map(entry -> entry.getKey() + " " + entry.getValue().getKind())
				.collect(Collectors.joining(", ", "[", "]"));
	}
}
