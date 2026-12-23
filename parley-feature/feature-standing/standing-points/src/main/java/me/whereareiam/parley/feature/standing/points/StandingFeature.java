package me.whereareiam.parley.feature.standing.points;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.exception.ParleyException;
import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.judge.ListenJudge;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.judge.Judgement;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * Standing as a feature of an agent. Before the agent answers a message, judges decide how it came across, which moves its
 * writer's points or ends a grudge; the model is only told how it regards them after that, in the words of their band. It
 * neither rates the message nor learns that it was rated, so nothing of that can get into its answer. When a judge cannot
 * answer, the points stay and the agent answers all the same.
 */
@Slf4j
@RequiredArgsConstructor
public final class StandingFeature implements AgentFeature {
	private final @NotNull PointsStanding standing;
	private final @NotNull ImpressionJudges judges;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Speaker speaker = exchange.getSpeaker();
		Apology before = standing.apology(speaker);
		Judging judging = new Judging(exchange);
		boolean forgiven = impressed(speaker, before, judging);

		return new Contribution(List.of(regard(speaker) + forgiveness(before, forgiven)), List.of(), judging.usage);
	}

	// Moves the points by what the message was, and returns whether it was an apology that ended a grudge. An insult is asked
	// about first, so one within an apology is not forgiven, and each message counts only once.
	private boolean impressed(Speaker speaker, Apology before, Judging judging) {
		try {
			Judgement hostile = judging.ask("hostile", judges.getHostile());
			if (hostile.isMeant()) {
				standing.adjust(speaker, -points(hostile));
				return false;
			}
			boolean sorry = before == Apology.ACCEPTABLE && judging.ask("an apology", judges.getApology()).isMeant();
			if (sorry) return standing.forgive(speaker).isPresent();

			Judgement kind = judging.ask("kind", judges.getKind());
			if (kind.isMeant()) standing.adjust(speaker, points(kind));
		} catch (ParleyException failure) {
			log.warn("[Standing] A message could not be judged, so its writer's points stay: {}", failure.getMessage());
		}

		return false;
	}

	// The surer the judge, the more the message counts.
	private int points(Judgement judgement) {
		return (int) Math.max(1, Math.round(standing.maxDelta() * judgement.getProbability()));
	}

	private String regard(Speaker speaker) {
		Stance stance = standing.stanceOf(speaker);

		return "How you regard " + speaker.getName() + " (" + stance.getBand() + "): " + standing.band(stance.getPoints()).getInstruction();
	}

	private static String forgiveness(Apology before, boolean forgiven) {
		if (forgiven) return " They apologize in their last message, and you forgive them: tell them so.";

		return switch (before) {
			case NOTHING_TO_FORGIVE -> "";
			case ACCEPTABLE -> " You have not forgiven them, so do not say that you do.";
			case TOO_SOON -> " You forgave them only recently and they hurt you again, so do not say that you forgive them: only kinder "
					+ "words over time change how you regard them.";
		};
	}

	// What the judges are asked about one message, and the tokens they took.
	@RequiredArgsConstructor
	private static final class Judging {
		private final @NotNull Exchange exchange;
		private @NotNull Usage usage = Usage.none();

		private Judgement ask(String asked, ListenJudge judge) {
			Judgement judgement = judge.judge(exchange);
			usage = usage.plus(judgement.getUsage());
			log.info("[Standing] The message {} was judged {} with {}", exchange.getId(), asked, judgement.getProbability());

			return judgement;
		}
	}
}
