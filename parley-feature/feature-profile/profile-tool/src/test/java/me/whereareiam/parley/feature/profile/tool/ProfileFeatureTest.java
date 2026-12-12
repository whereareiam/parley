package me.whereareiam.parley.feature.profile.tool;

import me.whereareiam.parley.feature.profile.model.Profile;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ProfileFeatureTest {
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), new Speaker("1", "Ann"), "what can Bob do?");

	private final ProfileFeature feature = new ProfileFeature((exchange, who) -> {
		Map<String, String> facts = new LinkedHashMap<>();
		facts.put("languages", "Russian (primary), English");
		facts.put("joined", "8 months ago");

		return who.equals("speaker") ? Optional.of(new Profile("Ann", facts)) : Optional.empty();
	});

	@Test
	void memberInfo_AnswersTheHostsFactsInOrder() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		assertEquals("Ann\nlanguages: Russian (primary), English\njoined: 8 months ago",
				tool.getAction().run(new TestArguments(Map.of("member", "speaker"))));
	}

	@Test
	void aMemberTheMessageDoesNotName_IsNotLookedUp() {
		Tool tool = feature.contribute(EXCHANGE).getTools().getFirst();

		assertEquals("There is no member 'Carl' in this message.", tool.getAction().run(new TestArguments(Map.of("member", "Carl"))));
	}
}
