package me.whereareiam.parley.testing;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.exception.HttpException;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.output.TokenUsage;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.function.Supplier;

/**
 * A chat model that answers from a script, in order, and keeps the requests it got. Answering after the script ran
 * out fails the test.
 */
public final class ScriptedModel implements ChatModel {
	private final Deque<Supplier<ChatResponse>> script = new ArrayDeque<>();
	private final List<ChatRequest> requests = Collections.synchronizedList(new ArrayList<>());

	/**
	 * Next answers with words.
	 *
	 * @param text the words
	 * @return this model
	 */
	public @NotNull ScriptedModel says(@NotNull String text) {
		script.add(() -> ChatResponse.builder().aiMessage(AiMessage.from(text)).build());
		return this;
	}

	/**
	 * Next answers with words, and reports the tokens it took.
	 *
	 * @param text   the words
	 * @param input  the tokens it read
	 * @param output the tokens it wrote
	 * @return this model
	 */
	public @NotNull ScriptedModel says(@NotNull String text, int input, int output) {
		script.add(() -> ChatResponse.builder().aiMessage(AiMessage.from(text)).tokenUsage(new TokenUsage(input, output)).build());

		return this;
	}

	/**
	 * Next calls a tool.
	 *
	 * @param tool      the tool's name
	 * @param arguments the arguments, a JSON object
	 * @return this model
	 */
	public @NotNull ScriptedModel calls(@NotNull String tool, @NotNull String arguments) {
		ToolExecutionRequest call = ToolExecutionRequest.builder().id("call-" + script.size()).name(tool).arguments(arguments).build();
		script.add(() -> ChatResponse.builder().aiMessage(AiMessage.from(List.of(call))).build());

		return this;
	}

	/**
	 * Next fails the way an HTTP status does.
	 *
	 * @param status the status
	 * @param body   the response's body
	 * @return this model
	 */
	public @NotNull ScriptedModel fails(int status, @NotNull String body) {
		script.add(() -> {
			throw new HttpException(status, body);
		});

		return this;
	}

	/**
	 * The requests the model got, oldest first.
	 *
	 * @return the requests
	 */
	public @NotNull List<ChatRequest> requests() {
		return List.copyOf(requests);
	}

	@Override
	public @NotNull ChatResponse doChat(@NotNull ChatRequest request) {
		requests.add(request);
		Supplier<ChatResponse> next = script.poll();
		if (next == null) throw new IllegalStateException("The scripted model was asked more often than its script answers");

		return next.get();
	}
}
