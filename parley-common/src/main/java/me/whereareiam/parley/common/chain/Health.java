package me.whereareiam.parley.common.chain;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.model.provider.Failure;
import me.whereareiam.parley.model.provider.HealthSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Which providers and models the chains skip, and until when. Shared by all chains of one {@code Parley}, so a
 * provider whose balance ran out is skipped by every chain that names it.
 */
@RequiredArgsConstructor
public final class Health {
	private final @NotNull HealthSettings settings;
	private final @NotNull Clock clock;
	private final Map<String, Instant> providers = new ConcurrentHashMap<>();
	private final Map<ModelReference, Instant> models = new ConcurrentHashMap<>();

	/**
	 * Whether a model may be asked now: neither it nor its provider is skipped.
	 *
	 * @param model the model
	 * @return whether it may be asked
	 */
	public boolean available(@NotNull ModelReference model) {
		Instant now = clock.instant();

		return !skipped(providers.get(model.getProvider()), now) && !skipped(models.get(model), now);
	}

	/**
	 * Skips a model, or its whole provider, for as long as the failure asks.
	 *
	 * @param model   the model that failed
	 * @param failure why it failed
	 */
	public void fail(@NotNull ModelReference model, @NotNull Failure failure) {
		Instant until = failure.getKind().isLasting() ? Instant.MAX : clock.instant().plus(pause(failure));
		if (failure.getKind().isProviderWide())
			providers.put(model.getProvider(), until);
		else
			models.put(model, until);
	}

	/**
	 * Forgets the failures of a model and its provider once it answered.
	 *
	 * @param model the model that answered
	 */
	public void recover(@NotNull ModelReference model) {
		providers.remove(model.getProvider());
		models.remove(model);
	}

	private Duration pause(Failure failure) {
		return switch (failure.getKind()) {
			case DOWN -> settings.getDown();
			case RATE_LIMITED -> failure.getRetryAfter() == null ? settings.getRateLimited() : failure.getRetryAfter();
			case OUT_OF_BALANCE -> settings.getOutOfBalance();
			case BAD_KEY, MISSING_MODEL, BAD_REQUEST -> Duration.ZERO;
		};
	}

	private static boolean skipped(Instant until, Instant now) {
		return until != null && now.isBefore(until);
	}
}
