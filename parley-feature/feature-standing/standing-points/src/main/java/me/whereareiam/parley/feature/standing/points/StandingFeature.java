package me.whereareiam.parley.feature.standing.points;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.feature.standing.model.Stance;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Standing as a feature of an agent: the model is told how it regards the member it answers, in the words of their
 * band, and records with the same answer how their message came across. While it holds a grudge an apology can end, it can
 * also accept one; when it forgave the member too recently, it is told not to say that it does.
 */
@RequiredArgsConstructor
public final class StandingFeature implements AgentFeature {
	/**
	 * The name of the tool that records an impression, as the model sees it.
	 */
	static final String TOOL = "note_impression";

	/**
	 * The name of the tool that accepts an apology, as the model sees it.
	 */
	static final String FORGIVE = "accept_apology";

	private final @NotNull PointsStanding standing;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Speaker speaker = exchange.getSpeaker();
		String regard = regard(speaker, standing.stanceOf(speaker))
				+ " Before you answer their last message, call " + TOOL + " once to record how it came across.";
		AtomicBoolean forgave = new AtomicBoolean();
		Tool impression = impression(speaker, forgave);

		return switch (standing.apology(speaker)) {
			case NOTHING_TO_FORGIVE -> new Contribution(List.of(regard), List.of(impression));
			case ACCEPTABLE -> new Contribution(List.of(regard + " When it is an apology, even a short one, call "
					+ FORGIVE + " instead, and only then say that you forgive them."), List.of(impression, forgive(speaker, forgave)));
			case TOO_SOON -> new Contribution(List.of(regard + " You forgave them only recently and they hurt you again, so do not say "
					+ "that you forgive them: only kinder words over time change how you regard them."), List.of(impression));
		};
	}

	private Tool impression(Speaker speaker, AtomicBoolean forgave) {
		int maxDelta = standing.maxDelta();

		return Tool.named(TOOL)
				.describedAs("Records how the last message came across: positive for kind, thoughtful or helpful words, "
						+ "negative for rude, hostile or spiteful ones, 0 for ordinary talk.")
				.whole("delta", "From -" + maxDelta + " to " + maxDelta)
				.text("reason", "A few words on why")
				.action(arguments -> {
					int delta = arguments.whole("delta");
					if (Math.abs(delta) > maxDelta)
						throw new ToolArgumentException("delta must be from -" + maxDelta + " to " + maxDelta + ".");
					// The apology it accepted is this same message, which does not count twice.
					if (forgave.get()) return "Already noted with the apology.";

					standing.adjust(speaker, delta);

					return "Noted.";
				});
	}

	private Tool forgive(Speaker speaker, AtomicBoolean forgave) {
		return Tool.named(FORGIVE)
				.describedAs("Accepts the apology in the last message, which ends your grudge against its writer. A plain \"sorry\" is "
						+ "enough, without a reason or an explanation. Not for a joke, a demand to be forgiven, or an apology that comes "
						+ "with a new insult.")
				.text("reason", "A few words on why you believe it")
				.action(arguments -> standing.forgive(speaker).map(stance -> {
					forgave.set(true);

					return "Accepted. " + regard(speaker, stance) + " This replaces how you regarded them before.";
				}).orElse("There is nothing to forgive."));
	}

	private String regard(Speaker speaker, Stance stance) {
		return "How you regard " + speaker.getName() + " (" + stance.getBand() + "): " + standing.band(stance.getPoints()).getInstruction();
	}
}
