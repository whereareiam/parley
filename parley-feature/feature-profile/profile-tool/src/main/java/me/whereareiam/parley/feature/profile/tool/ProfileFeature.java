package me.whereareiam.parley.feature.profile.tool;

import lombok.RequiredArgsConstructor;
import me.whereareiam.parley.AgentFeature;
import me.whereareiam.parley.feature.profile.ProfileSource;
import me.whereareiam.parley.feature.profile.model.Profile;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.feature.Contribution;
import me.whereareiam.parley.model.feature.Tool;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Profiles as a feature of an agent: the tool {@code member_info} answers with the host's facts about the member it
 * answers, or one their message mentions.
 */
@RequiredArgsConstructor
public final class ProfileFeature implements AgentFeature {
	/**
	 * The tool's name, as the model sees it.
	 */
	static final String TOOL = "member_info";

	private final @NotNull ProfileSource source;

	@Override
	public @NotNull Contribution contribute(@NotNull Exchange exchange) {
		Tool memberInfo = Tool.named(TOOL)
				.describedAs("Facts the server keeps about a member, such as the languages they speak, when they joined and "
						+ "their roles: about the person you answer, or someone their message mentions.")
				.text("member", "\"speaker\" for the person you answer, or the name of a member their message mentions")
				.action(arguments -> lookUp(exchange, arguments.text("member").strip()));

		return new Contribution(List.of(), List.of(memberInfo));
	}

	private String lookUp(Exchange exchange, String who) {
		Optional<Profile> profile = source.profile(exchange, who.isEmpty() ? "speaker" : who);

		return profile.map(ProfileFeature::describe).orElse("There is no member '" + who + "' in this message.");
	}

	private static String describe(Profile profile) {
		return profile.getName() + "\n" + profile.getFacts().entrySet().stream()
				.map(fact -> fact.getKey() + ": " + fact.getValue())
				.collect(Collectors.joining("\n"));
	}
}
