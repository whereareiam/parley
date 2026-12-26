package me.whereareiam.parley.common.chain;

import dev.langchain4j.exception.LangChain4jException;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.model.chat.response.ChatResponse;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import me.whereareiam.parley.ChatProtocol;
import me.whereareiam.parley.exception.ChainExhaustedException;
import me.whereareiam.parley.exception.RefusedRequestException;
import me.whereareiam.parley.model.answer.Finish;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.provider.Failure;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.type.FailureKind;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A chain of models, itself a LangChain4j chat model: a request goes to the first model that is not skipped, and on
 * to the next when it fails. What failed is skipped for as long as its failure asks, by every chain of the same
 * {@link Health}.
 */
@Slf4j
public final class ProviderChain implements ChatModel {
	private final String name;
	private final List<Link> links;
	private final Health health;

	/**
	 * Creates a chain.
	 *
	 * @param name   the chain's name
	 * @param links  its models, first asked first
	 * @param health which providers and models are skipped
	 */
	public ProviderChain(@NotNull String name, @NotNull List<Link> links, @NotNull Health health) {
		this.name = name;
		this.links = List.copyOf(links);
		this.health = health;
	}

	/**
	 * Asks the models in order until one answers.
	 *
	 * @param request the request, without a model name
	 * @return the answer and the model that wrote it
	 * @throws ChainExhaustedException  when every model failed or is skipped
	 * @throws RefusedRequestException when a model refused the request as malformed
	 */
	public @NotNull Answer answer(@NotNull ChatRequest request) {
		Map<ModelReference, Failure> failures = new LinkedHashMap<>();
		List<ModelReference> skipped = new ArrayList<>();

		for (Link link : links) {
			if (!health.available(link.getReference())) {
				skipped.add(link.getReference());
				continue;
			}

			try {
				ChatResponse response = link.getModel().chat(withRoom(request, link.getReserved()));
				health.recover(link.getReference());
				return link.answered(response);
			} catch (LangChain4jException exception) {
				Failure failure = FailureReading.read(exception, link.getBalanceMarkers());
				if (failure.getKind() == FailureKind.BAD_REQUEST) throw new RefusedRequestException(link.getReference(), failure);

				log.warn("{} of the chain '{}' failed ({}), the next model is asked: {}", link.getReference(), name, failure.getKind(),
						failure.getDetail());
				health.fail(link.getReference(), failure);
				failures.put(link.getReference(), failure);
			}
		}

		throw new ChainExhaustedException(name, failures, skipped);
	}

	// A request whose most tokens leave the model room for what it writes beside its answer.
	private static ChatRequest withRoom(ChatRequest request, int reserved) {
		Integer most = request.maxOutputTokens();
		if (reserved <= 0 || most == null) return request;

		return request.toBuilder()
				.parameters(request.parameters().overrideWith(ChatRequestParameters.builder().maxOutputTokens(most + reserved).build()))
				.build();
	}

	/**
	 * Asks the models in order until one answers, for LangChain4j's own callers.
	 *
	 * @param request the request, without a model name
	 * @return the answer
	 */
	@Override
	public @NotNull ChatResponse doChat(@NotNull ChatRequest request) {
		return answer(request).getResponse();
	}

	/**
	 * One model of a chain.
	 */
	@Value
	public static class Link {
		@NotNull ModelReference reference;
		@NotNull ChatModel model;
		@NotNull List<String> balanceMarkers;

		/**
		 * The protocol its provider speaks, which reads how the model's message ended and what it took from its responses.
		 */
		@NotNull ChatProtocol protocol;

		/**
		 * The tokens the model writes beside its answer, which a request's most leaves room for.
		 */
		int reserved;

		/**
		 * Creates a link.
		 *
		 * @param reference      the model, as settings write it
		 * @param model          its chat model
		 * @param balanceMarkers words in an error's body, in lower case, that mean its provider's balance ran out
		 * @param protocol       the protocol its provider speaks
		 * @param reserved       the tokens the model writes beside its answer
		 */
		public Link(@NotNull ModelReference reference, @NotNull ChatModel model, @NotNull List<String> balanceMarkers,
				@NotNull ChatProtocol protocol, int reserved) {
			this.reference = reference;
			this.model = model;
			this.balanceMarkers = List.copyOf(balanceMarkers);
			this.protocol = protocol;
			this.reserved = reserved;
		}

		private Answer answered(ChatResponse response) {
			Finish finish = new Finish(protocol.ending(response), protocol.content(response));

			return new Answer(response, reference, finish, protocol.usage(response));
		}
	}

	/**
	 * A chain's answer: the model's response, the model that wrote it, how its message ended, and the tokens it took.
	 */
	@Value
	public static class Answer {
		@NotNull ChatResponse response;
		@NotNull ModelReference model;
		@NotNull Finish finish;
		@NotNull Usage usage;
	}
}
