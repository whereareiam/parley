package me.whereareiam.parley.feature.standing.points;

import me.whereareiam.parley.feature.standing.StandingStore;
import me.whereareiam.parley.feature.standing.model.Regard;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Regards in memory.
 */
final class MapStore implements StandingStore {
	private final Map<String, Regard> regards = new HashMap<>();

	@Override
	public Optional<Regard> regard(String speakerId) {
		return Optional.ofNullable(regards.get(speakerId));
	}

	@Override
	public void save(String speakerId, Regard regard) {
		regards.put(speakerId, regard);
	}
}
