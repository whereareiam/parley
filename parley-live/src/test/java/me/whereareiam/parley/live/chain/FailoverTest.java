package me.whereareiam.parley.live.chain;

import me.whereareiam.parley.Agent;
import me.whereareiam.parley.live.LiveParley;
import me.whereareiam.parley.model.answer.Reply;
import me.whereareiam.parley.model.chat.ChatScope;
import me.whereareiam.parley.model.chat.Exchange;
import me.whereareiam.parley.model.chat.Speaker;
import me.whereareiam.parley.testing.MemoryTranscript;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

@Tag("live")
class FailoverTest {
	@Test
	void aProviderThatRefusesTheKey_IsSkippedAndTheNextAnswers() {
		Agent agent = LiveParley.agent("You are Yui, a friendly Discord bot. Answer in one short sentence.", new MemoryTranscript(),
				List.of());

		Reply reply = agent.respond(new Exchange("1", ChatScope.channel("general"), new Speaker("1", "Ann"), "Hi Yui, how are you?"));

		assertEquals(LiveParley.REAL, reply.getModel());
		assertFalse(reply.getText().isBlank());
	}
}
