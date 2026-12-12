package me.whereareiam.parley.feature.standing.points;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.agent.tool.ToolSpecification;
import dev.langchain4j.model.chat.request.json.JsonObjectSchema;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.AgentFeature;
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

	private static final ObjectMapper JSON = new ObjectMapper();

	private final @NotNull PointsStanding standing;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Speaker speaker = exchange.getSpeaker();
		Stance stance = standing.stanceOf(speaker);
		String regard = "How you regard " + speaker.getName() + " (" + stance.getBand() + "): "
				+ standing.band(stance.getPoints()).getInstruction()
				+ " Before you answer their last message, call " + TOOL + " once to record how it came across.";

		return new Contribution(List.of(regard), List.of(new Tool(specification(), arguments -> note(speaker, arguments))));
	}

	private ToolSpecification specification() {
		int maxDelta = standing.maxDelta();
		return ToolSpecification.builder()
				.name(TOOL)
				.description("Records how the last message came across: positive for kind, thoughtful or helpful words, "
						+ "negative for rude, hostile or spiteful ones, 0 for ordinary talk.")
				.parameters(JsonObjectSchema.builder()
						.addIntegerProperty("delta", "From -" + maxDelta + " to " + maxDelta)
						.addStringProperty("reason", "A few words on why")
						.required("delta", "reason")
						.build())
				.build();
	}

	private String note(Speaker speaker, String arguments) {
		int maxDelta = standing.maxDelta();
		JsonNode delta;
		try {
			delta = JSON.readTree(arguments).path("delta");
		} catch (JsonProcessingException exception) {
			return "The arguments are not JSON: " + exception.getOriginalMessage();
		}

		if (!delta.canConvertToInt()) return "delta must be a whole number from -" + maxDelta + " to " + maxDelta + ".";

		standing.adjust(speaker, delta.intValue());

		return "Noted.";
	}
}
