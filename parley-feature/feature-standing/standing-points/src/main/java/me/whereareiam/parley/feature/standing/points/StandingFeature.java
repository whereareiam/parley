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

/**
 * Standing as a feature of an agent: the model is told how it regards the member it answers, in the words of their
 * band, and records with the same answer how their message came across.
 */
@RequiredArgsConstructor
public final class StandingFeature implements AgentFeature {
	/**
	 * The tool's name, as the model sees it.
	 */
	static final String TOOL = "note_impression";

	private final @NotNull PointsStanding standing;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Speaker speaker = exchange.getSpeaker();
		Stance stance = standing.stanceOf(speaker);
		String regard = "How you regard " + speaker.getName() + " (" + stance.getBand() + "): "
				+ standing.band(stance.getPoints()).getInstruction()
				+ " Before you answer their last message, call " + TOOL + " once to record how it came across.";

		return new Contribution(List.of(regard), List.of(tool(speaker)));
	}

	private Tool tool(Speaker speaker) {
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

					standing.adjust(speaker, delta);

					return "Noted.";
				});
	}
}
