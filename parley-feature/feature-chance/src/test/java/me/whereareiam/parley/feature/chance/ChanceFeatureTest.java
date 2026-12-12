package me.whereareiam.parley.feature.chance;

import me.whereareiam.parley.exception.ToolArgumentException;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.feature.Tool;
import me.whereareiam.parley.testing.TestArguments;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChanceFeatureTest {
	private static final Exchange EXCHANGE = new Exchange("m1", ChatScope.channel("general"), new Speaker("1", "Ann"), "roll for me");

	private final ChanceFeature feature = new ChanceFeature(new Random(7));

	@Test
	void dice_AreRolledWithEachDieShown() {
		String rolled = feature.roll("3d6+2");

		assertTrue(rolled.matches("\\d+ \\(\\d \\+ \\d \\+ \\d \\+ 2\\)"), rolled);
		int total = Integer.parseInt(rolled.substring(0, rolled.indexOf(' ')));
		assertTrue(total >= 5 && total <= 20, rolled);
	}

	@Test
	void diceNotWrittenAsDice_AreAMistake() {
		assertThrows(ToolArgumentException.class, () -> feature.roll("six"));
		assertThrows(ToolArgumentException.class, () -> feature.roll("500d6"));
	}

	@Test
	void pick_ChoosesOneOfTheOptions() {
		Tool pick = feature.contribute(EXCHANGE).getTools().get(1);

		String chosen = pick.getAction().run(new TestArguments(Map.of("options", List.of("pizza", "sushi"))));

		assertTrue(List.of("pizza", "sushi").contains(chosen));
		assertEquals("pick", pick.getSpecification().name());
	}
}
