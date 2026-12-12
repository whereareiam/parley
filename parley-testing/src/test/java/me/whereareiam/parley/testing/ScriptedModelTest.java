package me.whereareiam.parley.testing;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.exception.HttpException;
import dev.langchain4j.model.chat.request.ChatRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScriptedModelTest {
	private static final ChatRequest REQUEST = ChatRequest.builder().messages(UserMessage.from("hi")).build();

	@Test
	void theScript_IsAnsweredInOrderAndTheRequestsAreKept() {
		ScriptedModel model = new ScriptedModel().calls("lookup", "{}").fails(503, "down").says("done");

		assertEquals("lookup", model.chat(REQUEST).aiMessage().toolExecutionRequests().getFirst().name());
		assertEquals(503, assertThrows(HttpException.class, () -> model.chat(REQUEST)).statusCode());
		assertEquals("done", model.chat(REQUEST).aiMessage().text());
		assertEquals(3, model.requests().size());
	}

	@Test
	void askingPastTheScript_Fails() {
		assertThrows(IllegalStateException.class, () -> new ScriptedModel().chat(REQUEST));
	}
}
