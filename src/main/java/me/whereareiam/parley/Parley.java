package me.whereareiam.parley;

import dev.langchain4j.model.chat.ChatModel;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.common.agent.ChatAgent;
import me.whereareiam.parley.common.chain.Health;
import me.whereareiam.parley.common.chain.ProviderChain;
import me.whereareiam.parley.model.AgentSettings;
import me.whereareiam.parley.model.ParleySettings;
import me.whereareiam.parley.model.provider.ChainSettings;
import me.whereareiam.parley.model.provider.ModelReference;
import me.whereareiam.parley.model.provider.ProviderSettings;
import org.jetbrains.annotations.NotNull;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The door a host builds its agents with, and the only part of Parley's standard implementation a host names: the
 * providers and chains of its settings, built once, and the agents that ask them. A host builds it again when its
 * settings change; the chains then forget what failed.
 */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Parley {
	private final Map<String, ProviderChain> chains;
	private final Clock clock;

	/**
	 * Builds the chains of a host's settings.
	 *
	 * @param settings  the providers, chains and health settings
	 * @param protocols the protocols the host ships, such as the Claude API's
	 * @param clock     the clock failures and the age of an agent's history are timed by
	 * @return the door
	 * @throws IllegalArgumentException when a chain names an unknown provider, or a provider an unknown protocol
	 */
	public static @NotNull Parley of(@NotNull ParleySettings settings, @NotNull List<ProviderProtocol> protocols, @NotNull Clock clock) {
		Links links = new Links(byName(settings.getProviders(), ProviderSettings::getName), byName(protocols, ProviderProtocol::name));
		Health health = new Health(settings.getHealth(), clock);

		return new Parley(settings.getChains().stream().collect(Collectors.toUnmodifiableMap(
				ChainSettings::getName, chain -> new ProviderChain(chain.getName(), links.of(chain), health))), clock);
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
		return new ChatAgent(settings, providerChain(settings.getChain()), transcript, List.copyOf(features), clock);
	}

	/**
	 * One of the chains, as a LangChain4j chat model that asks its models in order.
	 *
	 * @param name the chain's name
	 * @return the chain
	 * @throws IllegalArgumentException when no chain has the name
	 */
	public @NotNull ChatModel chain(@NotNull String name) {
		return providerChain(name);
	}

	private ProviderChain providerChain(String name) {
		ProviderChain chain = chains.get(name);
		if (chain == null) throw new IllegalArgumentException("There is no chain '" + name + "'; the chains are " + chains.keySet());

		return chain;
	}

	private static <T> Map<String, T> byName(List<T> values, Function<T, String> name) {
		return values.stream().collect(Collectors.toUnmodifiableMap(name, Function.identity(), (first, second) -> {
			throw new IllegalArgumentException("The name '" + name.apply(first) + "' is given twice");
		}));
	}

	// The models of a chain, each built by its provider's protocol.
	private record Links(Map<String, ProviderSettings> providers, Map<String, ProviderProtocol> protocols) {
		List<ProviderChain.Link> of(ChainSettings chain) {
			List<ProviderChain.Link> links = new ArrayList<>();
			for (ModelReference reference : chain.getModels())
				links.add(link(chain.getName(), reference));

			return links;
		}

		private ProviderChain.Link link(String chain, ModelReference reference) {
			ProviderSettings provider = providers.get(reference.getProvider());
			if (provider == null)
				throw new IllegalArgumentException("The chain '" + chain + "' names the unknown provider '" + reference.getProvider()
						+ "'");

			ProviderProtocol protocol = protocols.get(provider.getProtocol());
			if (protocol == null)
				throw new IllegalArgumentException("The provider '" + provider.getName() + "' speaks the unknown protocol '"
						+ provider.getProtocol() + "'; the protocols are " + protocols.keySet());

			ChatModel model = protocol.model(provider, reference.getModel());
			List<String> markers = new ArrayList<>(protocol.balanceMarkers());
			markers.addAll(provider.getBalanceMarkers());

			return new ProviderChain.Link(reference, model, markers);
		}
	}
}
