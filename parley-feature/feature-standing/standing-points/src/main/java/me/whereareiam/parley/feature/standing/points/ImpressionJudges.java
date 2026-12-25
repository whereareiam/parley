package me.whereareiam.parley.feature.standing.points;

import lombok.Value;
import me.whereareiam.parley.judge.ListenJudge;
import org.jetbrains.annotations.NotNull;

import java.util.function.Function;

/**
 * The judges that decide how a member's message came across, one for each question the standing asks.
 */
@Value
public class ImpressionJudges {
	// A judge only reads who wrote each line. Without this, it has to guess whom a bare "sorry" is said to.
	private static final String ADDRESSEE = "The last message is one {name} answers: unless it names or answers somebody else, it is "
			+ "said to {name}. ";

	/**
	 * Asked whether a message is hostile to the agent; {@code {name}} stands for its name.
	 */
	public static final String HOSTILE = ADDRESSEE + "Is the last message hostile to {name}: does its writer insult, mock, "
			+ "belittle or threaten {name}, or tell {name} to shut up? An apology that carries a new insult is hostile "
			+ "too. Not when its writer regrets earlier words, is only blunt, disagrees or complains about something else, or is rude "
			+ "to somebody else.";

	/**
	 * Asked whether a message is a sincere apology to the agent; {@code {name}} stands for its name.
	 */
	public static final String APOLOGY = ADDRESSEE + "Does the writer of the last message apologize to {name} for how they treated "
			+ "{name}? A plain \"sorry\" to {name} is enough, and so is asking {name} to forgive them, in any language and however "
			+ "casual, without a reason. Not when \"sorry\" only introduces a question, a request or a correction, or when it is a "
			+ "joke, an order to forgive them, or an apology to somebody else.";

	/**
	 * Asked whether a message is kind to the agent; {@code {name}} stands for its name.
	 */
	public static final String KIND = ADDRESSEE + "Is the last message kind to {name}: does its writer thank, praise, comfort "
			+ "or apologize to {name}, or show {name} affection? Not when it is an ordinary greeting, question, request or remark, "
			+ "however polite, when \"sorry\" only introduces one of these or a correction, or when it is kind to somebody else.";

	/**
	 * Whether the message is hostile.
	 */
	@NotNull ListenJudge hostile;

	/**
	 * Whether the message is a sincere apology.
	 */
	@NotNull ListenJudge apology;

	/**
	 * Whether the message is kind.
	 */
	@NotNull ListenJudge kind;

	/**
	 * The judges of the standing's own questions.
	 *
	 * @param name  the agent's name, the way its chat calls it
	 * @param judge gives the judge of a question about the last message, such as one of {@code Parley.listenJudge}
	 * @return the judges
	 */
	public static @NotNull ImpressionJudges of(@NotNull String name, @NotNull Function<String, ListenJudge> judge) {
		return new ImpressionJudges(
				judge.apply(HOSTILE.replace("{name}", name)),
				judge.apply(APOLOGY.replace("{name}", name)),
				judge.apply(KIND.replace("{name}", name)));
	}
}
