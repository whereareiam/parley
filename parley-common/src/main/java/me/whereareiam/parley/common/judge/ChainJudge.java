package me.whereareiam.parley.common.judge;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.output.TokenUsage;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.judge.Estimate;
import org.jetbrains.annotations.NotNull;

import java.util.Locale;
import java.util.Objects;

/**
 * A judge over a chain, for a host without a judging provider: it asks the chain's models the question with a short
 * prompt and reads their yes as certain and their no as certain not.
 */
@RequiredArgsConstructor
public final class ChainJudge implements Judge {
	/**
	 * What the models are told before the chat and the question.
	 */
	static final String INSTRUCTIONS = "You judge a chat from its last lines, which start with the name of who wrote them. "
			+ "Answer the question about it with one word: yes or no.";

	private final @NotNull ProviderChain chain;

	@Override
	public @NotNull Estimate estimate(@NotNull String scene, @NotNull String question) {
		ChatRequest request = ChatRequest.builder()
				.messages(SystemMessage.from(INSTRUCTIONS), UserMessage.from(scene + "\n\nQuestion: " + question))
				.build();
		ProviderChain.Answer answer = chain.answer(request);
		String said = Objects.requireNonNullElse(answer.getResponse().aiMessage().text(), "").strip();
		String word = said.toLowerCase(Locale.ROOT);
		Usage usage = usage(answer.getResponse().tokenUsage());

		if (word.startsWith("yes")) return new Estimate(1, usage);
		if (word.startsWith("no")) return new Estimate(0, usage);

		throw new JudgeFailedException(answer.getModel().toString(), "it answered neither yes nor no: " + said);
	}

	private static Usage usage(TokenUsage tokens) {
		if (tokens == null) return Usage.none();

		return new Usage(Objects.requireNonNullElse(tokens.inputTokenCount(), 0), Objects.requireNonNullElse(tokens.outputTokenCount(), 0));
	}
}
