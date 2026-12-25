package me.whereareiam.parley.common.judge;

import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.exception.JudgeFailedException;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.judge.Estimate;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

/**
 * A judge over a chain, for a host without a judging provider: it asks the chain's models the question with a short
 * prompt, lets them weigh it in a sentence, and reads their yes as certain and their no as certain not.
 */
@RequiredArgsConstructor
public final class ChainJudge implements Judge {
	/**
	 * What the models are told before the chat and the question. They weigh it in words first, since a small model that does
	 * not think guesses when it may only say yes or no.
	 */
	static final String INSTRUCTIONS = "You judge a chat from its last lines, which start with the name of who wrote them. "
			+ "First weigh the question about it in one short sentence. Then write the answer that follows from it on a line of its "
			+ "own: \"Answer: yes\" or \"Answer: no\".";

	private final @NotNull ProviderChain chain;

	@Override
	public @NotNull Estimate estimate(@NotNull String scene, @NotNull String question) {
		ChatRequest request = ChatRequest.builder()
				.messages(SystemMessage.from(INSTRUCTIONS), UserMessage.from(scene + "\n\nQuestion: " + question))
				.build();
		ProviderChain.Answer answer = chain.answer(request);
		String said = Objects.requireNonNullElse(answer.getResponse().aiMessage().text(), "").strip();
		Usage usage = answer.getUsage();

		return Verdict.of(said)
				.map(verdict -> new Estimate(verdict.getProbability(), usage))
				.orElseThrow(() -> new JudgeFailedException(answer.getModel().toString(), "it answered neither yes nor no: " + said));
	}
}
