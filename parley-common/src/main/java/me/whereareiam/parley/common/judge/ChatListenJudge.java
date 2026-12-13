package me.whereareiam.parley.common.judge;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.Transcript;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.judge.ListenJudge;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.model.judge.Estimate;
import me.whereareiam.parley.model.judge.Judgement;
import me.whereareiam.parley.model.judge.ListenSettings;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/**
 * The standard listen judge: it hands its judge the last lines of the message's scope and the message, each written
 * {@code name: text}, with the question of its settings, and holds the message meant for the agent when the
 * probability reaches the threshold.
 */
@RequiredArgsConstructor
public final class ChatListenJudge implements ListenJudge {
	private final @NotNull ListenSettings settings;
	private final @NotNull Judge judge;
	private final @NotNull Transcript transcript;

	@Override
	public @NotNull Judgement judge(@NotNull Exchange exchange) {
		Estimate estimate = judge.estimate(scene(exchange), settings.getQuestion());
		boolean meant = estimate.getProbability() >= settings.getThreshold();

		return new Judgement(meant, estimate.getProbability(), estimate.getUsage());
	}

	// The lines before the message, oldest first, then the message itself.
	private String scene(Exchange exchange) {
		List<Utterance> recent = settings.getLines() > 0 ? transcript.recent(exchange, settings.getLines()) : List.of();
		List<String> lines = new ArrayList<>();
		for (Utterance utterance : recent)
			lines.add(utterance.getSpeaker().getName() + ": " + utterance.getText());
		lines.add(exchange.getSpeaker().getName() + ": " + exchange.getText());

		return String.join("\n", lines);
	}
}
