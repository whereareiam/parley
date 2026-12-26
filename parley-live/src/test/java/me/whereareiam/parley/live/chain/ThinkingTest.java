package me.whereareiam.parley.live.chain;

import me.whereareiam.parley.feature.clock.ClockFeature;
import me.whereareiam.parley.live.LiveParley;
import me.whereareiam.parley.model.answer.Reply;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.model.provider.ChainModel;
import me.whereareiam.parley.model.provider.Thinking;
import me.whereareiam.parley.type.Effort;
import me.whereareiam.parley.type.Ending;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.time.Clock;
import java.time.ZoneOffset;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Each thinking against models that take it, over a round of tools, since the API wants a model's thinking back with them.
 */
@Tag("live")
class ThinkingTest {
	private static final ClockFeature CLOCK = new ClockFeature(Clock.systemUTC(), ZoneOffset.UTC);

	private static Stream<Arguments> taken() {
		return Stream.of(
				Arguments.of("claude-haiku-5-5", Thinking.off()),
				Arguments.of("claude-haiku-5-5", Thinking.modelDefault()),
				Arguments.of("claude-haiku-5-5", Thinking.of(Effort.HIGH)),
				Arguments.of("claude-opus-5-6", Thinking.modelDefault()),
				Arguments.of("claude-opus-5-6", Thinking.of(Effort.LOW)),
				Arguments.of("claude-sonnet-5-6", Thinking.of(Effort.LOW)));
	}

	@ParameterizedTest
	@MethodSource("taken")
	void aModel_AnswersWithATool_ThinkingAsFarAsItsChainSays(String model, Thinking thinking) {
		Reply reply = LiveParley.agent(ChainModel.parse("claude/" + model, thinking), 200,
						"You are Yui, a Discord bot. Look up the time with your tool. Answer in one short sentence.", List.of(CLOCK))
				.respond(new Exchange("1", ChatScope.channel("general"), new Speaker("1", "Ann"), "Yui, what time is it?"));

		assertEquals(1, reply.getTools().size());
		assertEquals(Ending.ANSWERED, reply.getFinish().getEnding());
		assertFalse(reply.getText().isBlank());
	}
}
