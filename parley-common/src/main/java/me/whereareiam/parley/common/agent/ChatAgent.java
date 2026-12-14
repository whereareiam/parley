package me.whereareiam.parley.common.agent;

import dev.langchain4j.agent.tool.ToolExecutionRequest;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ToolExecutionResultMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.request.ToolChoice;
import dev.langchain4j.model.output.TokenUsage;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.Agent;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.Transcript;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.answer.Finish;
import me.whereareiam.parley.model.answer.Reply;
import me.whereareiam.parley.model.answer.ToolUse;
import me.whereareiam.parley.model.answer.Usage;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.chat.Utterance;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.type.ContentKind;
import me.whereareiam.parley.type.Ending;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * The standard agent: it asks each feature what it adds, reads its scope's history no older than its history age,
 * and asks its chain, running the tools the model calls until the model answers or its rounds of tools are used up. A
 * model that ends with only its thinking is asked once to write its answer; the reply says how the model's last message
 * ended.
 */
@RequiredArgsConstructor
public final class ChatAgent implements Agent {
	/**
	 * Asked of a model that ended with nothing but its thinking, once.
	 */
	static final String FINISH = "Now write your answer to the last message.";

	/**
	 * How each kind of content shows in a model's message.
	 */
	private static final Map<ContentKind, Predicate<AiMessage>> CONTENT = Map.of(
			ContentKind.TEXT, message -> message.text() != null && !message.text().isBlank(),
			ContentKind.THINKING, message -> message.thinking() != null && !message.thinking().isBlank(),
			ContentKind.TOOL_CALLS, AiMessage::hasToolExecutionRequests);

	private final @NotNull AgentSettings settings;
	private final @NotNull ProviderChain chain;
	private final @NotNull Transcript transcript;
	private final @NotNull List<AgentFeature> features;
	private final @NotNull Clock clock;

	@Override
	public @NotNull String name() {
		return settings.getName();
	}

	@Override
	public @NotNull Reply respond(@NotNull Exchange exchange) {
		Instant asked = clock.instant();
		List<Contribution> contributions = features.stream().map(feature -> feature.contribute(exchange)).toList();
		List<ChatMessage> messages = Conversation.messages(settings.getInstructions(), contributions, history(exchange, asked), exchange);
		Toolbox toolbox = new Toolbox(contributions);

		Reply reply = answer(messages, toolbox);
		Speaker self = new Speaker(settings.getName(), settings.getName());
		transcript.record(exchange.getScope(), Utterance.member(exchange.getSpeaker(), exchange.getText(), asked));
		transcript.record(exchange.getScope(), Utterance.agent(self, reply.getText(), clock.instant()));

		return reply;
	}

	// The latest messages before the one answered, without those older than the history age; that one is read anyway.
	private List<Utterance> history(Exchange exchange, Instant asked) {
		List<Utterance> recent = transcript.recent(exchange, settings.getHistoryLimit());
		Duration age = settings.getHistoryAge();
		if (age == null) return recent;

		Instant oldest = asked.minus(age);

		return recent.stream().filter(utterance -> !utterance.getAt().isBefore(oldest)).toList();
	}

	// The last round offers no tools, so the model has to answer in words; what it says then is the answer. A model that
	// ended with nothing but its thinking is asked once to write its answer.
	private Reply answer(List<ChatMessage> messages, Toolbox toolbox) {
		List<ToolUse> uses = new ArrayList<>();
		Usage usage = Usage.none();
		boolean asked = false;
		for (int round = 0; ; round++) {
			boolean last = toolbox.isEmpty() || round >= settings.getToolRounds() || asked;
			ProviderChain.Answer answer = chain.answer(request(messages, toolbox, last));
			AiMessage message = answer.getResponse().aiMessage();
			usage = usage.plus(usage(answer.getResponse().tokenUsage()));
			Finish finish = new Finish(answer.getEnding(), content(message));

			if (!asked && thoughtOnly(finish)) {
				asked = true;
				messages.add(message);
				messages.add(UserMessage.from(FINISH));
				continue;
			}
			if (last || !message.hasToolExecutionRequests())
				return new Reply(Objects.requireNonNullElse(message.text(), ""), answer.getModel(), uses, usage, finish);

			messages.add(message);
			for (ToolExecutionRequest call : message.toolExecutionRequests()) {
				ToolUse use = toolbox.run(call);
				uses.add(use);
				messages.add(ToolExecutionResultMessage.from(call, use.getResult()));
			}
		}
	}

	// What the model's message held.
	private static Set<ContentKind> content(AiMessage message) {
		return CONTENT.entrySet().stream()
				.filter(kind -> kind.getValue().test(message))
				.map(Map.Entry::getKey)
				.collect(Collectors.toCollection(() -> EnumSet.noneOf(ContentKind.class)));
	}

	// A model that finished having only thought, without a word of its answer.
	private static boolean thoughtOnly(Finish finish) {
		return finish.getEnding() == Ending.ANSWERED && finish.getContent().equals(Set.of(ContentKind.THINKING));
	}

	private static Usage usage(TokenUsage tokens) {
		if (tokens == null) return Usage.none();

		return new Usage(Objects.requireNonNullElse(tokens.inputTokenCount(), 0), Objects.requireNonNullElse(tokens.outputTokenCount(), 0));
	}

	private ChatRequest request(List<ChatMessage> messages, Toolbox toolbox, boolean last) {
		ChatRequest.Builder request = ChatRequest.builder().messages(messages);
		if (settings.getMaxReply() > 0) request.maxOutputTokens(settings.getMaxReply());
		if (!toolbox.isEmpty())
			request.toolSpecifications(toolbox.specifications()).toolChoice(last ? ToolChoice.NONE : ToolChoice.AUTO);

		return request.build();
	}
}
