package me.whereareiam.parley;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.ProviderSettings;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.type.ContentKind;
import me.whereareiam.parley.type.Ending;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The protocol of an API with chat models, such as the Claude API's or OpenAI's, which resellers speak too: it builds
 * the chat model of one model of a provider, says how such an API writes that a balance ran out, why a model stopped and
 * which tokens a response took, and how many tokens a model of a provider writes beside its answer.
 */
public interface ChatProtocol extends ProviderProtocol {
	/**
	 * Builds the chat model of one model of a provider. It retries nothing: the chain decides what follows a failure.
	 *
	 * @param provider the provider's settings
	 * @param model    the model's id at the provider
	 * @param thinking how far the model thinks before it answers
	 * @return the chat model
	 * @throws IllegalArgumentException when the protocol cannot set the thinking asked for
	 */
	@NotNull ChatModel model(@NotNull ProviderSettings provider, @NotNull String model, @NotNull Thinking thinking);

	/**
	 * Words in an error's body that mean the provider's balance or tokens ran out, in lower case. A provider's own
	 * settings may add more.
	 *
	 * @return the words
	 */
	@NotNull List<String> balanceMarkers();

	/**
	 * Why a model stopped writing, read from its response: by LangChain4j's finish reason, unless the protocol reads
	 * its API's own reason, which may say more, such as a refusal.
	 *
	 * @param response the model's response
	 * @return why it stopped
	 */
	default @NotNull Ending ending(@NotNull ChatResponse response) {
		if (response.finishReason() == null) return Ending.ANSWERED;

		return switch (response.finishReason()) {
			case STOP, TOOL_EXECUTION -> Ending.ANSWERED;
			case LENGTH -> Ending.CUT_OFF;
			case CONTENT_FILTER -> Ending.REFUSED;
			default -> Ending.OTHER;
		};
	}

	/**
	 * The tokens a response took, read from it: LangChain4j's counts of what the model read and wrote, unless the protocol
	 * reads its API's own, which tell apart what its cache served.
	 *
	 * @param response the model's response
	 * @return the tokens; none when the response counts none
	 */
	default @NotNull Usage usage(@NotNull ChatResponse response) {
		TokenUsage tokens = response.tokenUsage();
		if (tokens == null) return Usage.none();

		return Usage.builder()
				.input(Objects.requireNonNullElse(tokens.inputTokenCount(), 0))
				.output(Objects.requireNonNullElse(tokens.outputTokenCount(), 0))
				.build();
	}

	/**
	 * What a model's message held, read from its response: its words, its thinking and its tool calls, unless the protocol
	 * reads its API's own response, which may tell of thinking whose text it leaves out.
	 *
	 * @param response the model's response
	 * @return the kinds of content; empty for an empty message
	 */
	default @NotNull Set<ContentKind> content(@NotNull ChatResponse response) {
		return Arrays.stream(ContentKind.values())
				.filter(kind -> kind.isIn(response.aiMessage()))
				.collect(Collectors.toCollection(() -> EnumSet.noneOf(ContentKind.class)));
	}

	/**
	 * How many tokens a model writes beside its answer when it thinks so far, which the most tokens of a request must leave
	 * room for, as the answer's own most stays its own.
	 *
	 * @param thinking how far the model thinks before it answers
	 * @return the tokens; none by default
	 */
	default int reserved(@NotNull Thinking thinking) {
		return 0;
	}
}
