package me.whereareiam.parley.testing;

import me.whereareiam.parley.Transcript;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Utterance;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * A transcript kept in memory, for tests and hosts that need no history across restarts: a scope's latest
 * utterances, recorded as the agent answers.
 */
public final class MemoryTranscript implements Transcript {
	private final Map<ChatScope, List<Utterance>> scopes = new ConcurrentHashMap<>();

	@Override
	public @NotNull List<Utterance> recent(@NotNull Exchange exchange, int limit) {
		List<Utterance> utterances = scopes.getOrDefault(exchange.getScope(), List.of());
		synchronized (utterances) {
			return List.copyOf(utterances.subList(Math.max(0, utterances.size() - limit), utterances.size()));
		}
	}

	@Override
	public void record(@NotNull ChatScope scope, @NotNull Utterance utterance) {
		List<Utterance> utterances = scopes.computeIfAbsent(scope, key -> new ArrayList<>());
		synchronized (utterances) {
			utterances.add(utterance);
		}
	}
}
