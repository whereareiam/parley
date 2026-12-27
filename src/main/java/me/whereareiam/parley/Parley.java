package me.whereareiam.parley;

import dev.langchain4j.model.chat.ChatModel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.common.agent.ChatAgent;
import me.whereareiam.parley.common.chain.Health;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.common.judge.ChainClassifier;
import me.whereareiam.parley.common.judge.ChainJudge;
import me.whereareiam.parley.common.judge.ChatListenJudge;
import me.whereareiam.parley.judge.Classifier;
import me.whereareiam.parley.judge.Judge;
import me.whereareiam.parley.judge.JudgeProtocol;
import me.whereareiam.parley.judge.ListenJudge;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.judge.ClassifierSettings;
import me.whereareiam.parley.model.judge.JudgeSettings;
import me.whereareiam.parley.model.judge.ListenSettings;
import me.whereareiam.parley.model.provider.ChainModel;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The door a host builds its agents with, and the only part of Parley's standard implementation a host names: the
 * providers, chains and judges of its settings, built once, and the agents that ask them. A host builds it again when
 * its settings change; the chains then forget what failed.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Parley {
	private final Map<String, ProviderChain> chains;
	private final Map<String, Judge> judges;
	private final Clock clock;

	/**
	 * Builds the chains and judges of a host's settings.
	 *
	 * @param settings  the providers, chains, judges and health settings
	 * @param protocols the protocols the host ships, such as the Claude API's
	 * @param clock     the clock failures and the age of an agent's history are timed by
	 * @return the door
	 * @throws IllegalArgumentException when a chain or judge names an unknown provider or chain, or a provider an unknown
	 *                                  protocol or one that does not offer what is asked of it, such as
	 *                                  a model's thinking
	 */
	public static @NotNull Parley of(@NotNull ParleySettings settings, @NotNull List<ProviderProtocol> protocols, @NotNull Clock clock) {
		Links links = new Links(byName(settings.getProviders(), ProviderSettings::getName), byName(protocols, ProviderProtocol::name));
		Health health = new Health(settings.getHealth(), clock);
		Map<String, ProviderChain> chains = settings.getChains().stream().collect(Collectors.toUnmodifiableMap(
				ChainSettings::getName, chain -> new ProviderChain(chain.getName(), links.of(chain), health)));
		Map<String, Judge> judges = byName(settings.getJudges(), JudgeSettings::getName).entrySet().stream()
				.collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, judge -> links.judge(judge.getValue(), chains)));

		return new Parley(chains, judges, clock);
	}

	/**
	 * Builds an agent that asks one of the chains.
	 *
	 * @param settings   the agent's settings
	 * @param transcript where its history comes from
	 * @param features   what it has besides its chain, asked in order
	 * @return the agent
	 * @throws IllegalArgumentException when its chain is unknown
	 */
	public @NotNull Agent agent(@NotNull AgentSettings settings, @NotNull Transcript transcript, @NotNull List<AgentFeature> features) {
		return new ChatAgent(settings, chain(chains, settings.getChain()), transcript, List.copyOf(features), clock);
	}

	/**
	 * Builds the listen judge of an agent: it decides, with one of the judges, whether a message is meant for the
	 * agent while the agent only listens.
	 *
	 * @param settings   which judge, the question and the threshold
	 * @param transcript where the lines before the message come from, the agent's own
	 * @return the listen judge
	 * @throws IllegalArgumentException when its judge is unknown
	 */
	public @NotNull ListenJudge listenJudge(@NotNull ListenSettings settings, @NotNull Transcript transcript) {
		Judge judge = judges.get(settings.getJudge());
		if (judge == null)
			throw new IllegalArgumentException("There is no judge '" + settings.getJudge() + "'; the judges are " + judges.keySet());

		return new ChatListenJudge(settings, judge, transcript);
	}

	/**
	 * Builds a classifier, which says which of the host's categories a text falls into, with the models of one of the
	 * chains.
	 *
	 * @param settings which chain, what it is told and the categories
	 * @return the classifier
	 * @throws IllegalArgumentException when its chain is unknown, or it has no category or two of one name
	 */
	public @NotNull Classifier classifier(@NotNull ClassifierSettings settings) {
		return new ChainClassifier(settings, chain(chains, settings.getChain()));
	}

	/**
	 * One of the chains, as a LangChain4j chat model that asks its models in order.
	 *
	 * @param name the chain's name
	 * @return the chain
	 * @throws IllegalArgumentException when no chain has the name
	 */
	public @NotNull ChatModel chain(@NotNull String name) {
		return chain(chains, name);
	}

	private static ProviderChain chain(Map<String, ProviderChain> chains, String name) {
		ProviderChain chain = chains.get(name);
		if (chain == null) throw new IllegalArgumentException("There is no chain '" + name + "'; the chains are " + chains.keySet());

		return chain;
	}

	private static <T> Map<String, T> byName(List<T> values, Function<T, String> name) {
		return values.stream().collect(Collectors.toUnmodifiableMap(name, Function.identity(), (first, second) -> {
			throw new IllegalArgumentException("The name '" + name.apply(first) + "' is given twice");
		}));
	}

	// The models of chains and judges, each built by its provider's protocol.
	private record Links(Map<String, ProviderSettings> providers, Map<String, ProviderProtocol> protocols) {
		List<ProviderChain.Link> of(ChainSettings chain) {
			List<ProviderChain.Link> links = new ArrayList<>();
			for (ChainModel model : chain.getModels())
				links.add(link(chain.getName(), model));

			return links;
		}

		Judge judge(JudgeSettings judge, Map<String, ProviderChain> chains) {
			ModelReference reference = judge.getModel();
			if (reference == null) return new ChainJudge(chain(chains, Objects.requireNonNull(judge.getChain())));

			ProviderSettings provider = provider("judge", judge.getName(), reference);
			if (!(protocol(provider) instanceof JudgeProtocol protocol))
				throw new IllegalArgumentException("The judge '" + judge.getName() + "' names the provider '" + provider.getName()
						+ "', whose protocol '" + provider.getProtocol() + "' does not judge");

			return protocol.judge(provider, reference.getModel());
		}

		private ProviderChain.Link link(String chain, ChainModel link) {
			ModelReference reference = link.getReference();
			ProviderSettings provider = provider("chain", chain, reference);
			if (!(protocol(provider) instanceof ChatProtocol protocol))
				throw new IllegalArgumentException("The chain '" + chain + "' names the provider '" + provider.getName()
						+ "', whose protocol '" + provider.getProtocol() + "' has no chat models");

			ChatModel model = protocol.model(provider, reference.getModel(), link.getThinking());
			List<String> markers = new ArrayList<>(protocol.balanceMarkers());
			markers.addAll(provider.getBalanceMarkers());

			return new ProviderChain.Link(reference, model, markers, protocol, protocol.reserved(link.getThinking()));
		}

		private ProviderSettings provider(String kind, String name, ModelReference reference) {
			ProviderSettings provider = providers.get(reference.getProvider());
			if (provider == null)
				throw new IllegalArgumentException("The " + kind + " '" + name + "' names the unknown provider '" + reference.getProvider()
						+ "'");

			return provider;
		}

		private ProviderProtocol protocol(ProviderSettings provider) {
			ProviderProtocol protocol = protocols.get(provider.getProtocol());
			if (protocol == null)
				throw new IllegalArgumentException("The provider '" + provider.getName() + "' speaks the unknown protocol '"
						+ provider.getProtocol() + "'; the protocols are " + protocols.keySet());

			return protocol;
		}
	}
}
