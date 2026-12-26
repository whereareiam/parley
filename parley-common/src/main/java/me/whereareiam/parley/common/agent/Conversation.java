package me.whereareiam.parley.common.agent;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.parley.model.chat.Attachment;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.model.feature.Contribution;
import org.jetbrains.annotations.NotNull;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * The messages a model reads for one answer: the instructions, the scope's history with each speaker named, and the
 * message being answered, told apart from those of other people in the same turn. People often write one thought in several
 * messages, so what its writer wrote right before it, with nobody in between, is read as one message with it: on its own,
 * "right, Yui?" is taken for a call.
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class Conversation {
	/**
	 * Told to every model, since a chat's history mixes several people.
	 */
	static final String SPEAKERS = "Messages from people start with the name of who wrote them, as in \"Ann: hello\". "
			+ "Several people may talk in this chat. Write your answer without a name in front of it.";

	/**
	 * Told of the messages before the one being answered, by the name of who wrote that one: a model reads people's messages
	 * in a row as one turn, and would otherwise answer the earlier ones along with it.
	 */
	static final String LAST = "The message you answer is the last one, by %s. The messages before it are the chat so far, there "
			+ "only so that you understand it: they are not said to you now, so do not answer, greet or comment on them or their "
			+ "writers, unless the last message asks you to.";

	/**
	 * Stands before each message people wrote since the agent last spoke that is no part of the one being answered. Providers
	 * join those and the message being answered into one turn, where a model takes the writer of an earlier one for the person
	 * it answers, above all when the last message says little.
	 */
	static final String EARLIER = "[Earlier in the chat] ";

	/**
	 * The most time between two messages of one thought.
	 */
	static final Duration THOUGHT = Duration.ofMinutes(1);

	/**
	 * Builds the messages.
	 *
	 * @param instructions  who the agent is and how it answers
	 * @param contributions what its features add, in order
	 * @param history       the scope's history, oldest first
	 * @param exchange      the message being answered
	 * @param asked         when it was asked
	 * @return the messages, ready to be sent
	 */
	static @NotNull List<ChatMessage> messages(@NotNull String instructions, @NotNull List<Contribution> contributions,
			@NotNull List<Utterance> history, @NotNull Exchange exchange, @NotNull Instant asked) {
		List<ChatMessage> messages = new ArrayList<>();
		messages.add(SystemMessage.from(instructions(instructions, contributions, exchange.getSpeaker())));

		// A model's turn opens with a person's message, so the history's oldest replies of the agent are left out.
		List<Utterance> opened = history.stream().dropWhile(Utterance::isFromAgent).toList();
		int turn = lastTurn(opened);
		int thought = lastThought(opened, exchange.getSpeaker(), asked);
		for (int index = 0; index < thought; index++) {
			Utterance utterance = opened.get(index);
			String spoken = spoken(utterance.getSpeaker(), utterance.getText());
			if (utterance.isFromAgent()) messages.add(AiMessage.from(utterance.getText()));
			else messages.add(UserMessage.from(index < turn ? spoken : EARLIER + spoken));
		}

		List<String> lines = new ArrayList<>(opened.subList(thought, opened.size()).stream().map(Utterance::getText).toList());
		lines.add(withAttachments(exchange));
		messages.add(UserMessage.from(spoken(exchange.getSpeaker(), String.join("\n", lines))));

		return messages;
	}

	// Where the messages begin that people wrote since the agent last spoke.
	private static int lastTurn(List<Utterance> history) {
		int turn = history.size();
		while (turn > 0 && !history.get(turn - 1).isFromAgent()) turn--;

		return turn;
	}

	// Where the messages begin that belong to the one being answered: its writer's own right before it, each soon before the
	// next.
	private static int lastThought(List<Utterance> history, Speaker answered, Instant asked) {
		int thought = history.size();
		Instant next = asked;
		while (thought > 0 && continues(history.get(thought - 1), answered, next)) {
			thought--;
			next = history.get(thought).getAt();
		}

		return thought;
	}

	private static boolean continues(Utterance utterance, Speaker answered, Instant next) {
		if (utterance.isFromAgent() || !utterance.getSpeaker().getId().equals(answered.getId())) return false;

		return !utterance.getAt().isBefore(next.minus(THOUGHT));
	}

	private static String instructions(String instructions, List<Contribution> contributions, Speaker answered) {
		List<String> paragraphs = new ArrayList<>();
		paragraphs.add(instructions);
		paragraphs.add(SPEAKERS);
		paragraphs.add(LAST.formatted(answered.getName()));
		contributions.forEach(contribution -> paragraphs.addAll(contribution.getInstructions()));

		return String.join("\n\n", paragraphs);
	}

	// The message, then each attached file under its name.
	private static String withAttachments(Exchange exchange) {
		StringBuilder text = new StringBuilder(exchange.getText());
		for (Attachment attachment : exchange.getAttachments())
			text.append("\n\n[Attached file ").append(attachment.getName()).append("]\n").append(attachment.getText());

		return text.toString();
	}

	private static String spoken(Speaker speaker, String text) {
		return speaker.getName() + ": " + text;
	}
}
