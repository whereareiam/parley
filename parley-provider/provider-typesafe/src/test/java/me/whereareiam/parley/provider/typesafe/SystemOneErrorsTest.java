package me.whereareiam.parley.provider.typesafe;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SystemOneErrorsTest {
	@Test
	void aRefusedRequest_IsReadFromItsDetail() {
		assertEquals("Unknown model 'jev-0'", SystemOneErrors.detail("{\"detail\": \"Unknown model 'jev-0'\"}"));
	}

	@Test
	void validationErrors_AreJoined() {
		String body = "[{\"loc\": [\"body\", \"state\"], \"msg\": \"field required\"}, {\"loc\": [\"body\"], \"msg\": \"too long\"}]";

		assertEquals("field required; too long", SystemOneErrors.detail(body));
	}

	@Test
	void validationErrorsUnderDetail_AreJoined() {
		assertEquals("field required", SystemOneErrors.detail("{\"detail\": [{\"msg\": \"field required\"}]}"));
	}

	@Test
	void aBodyThatIsNotJson_IsTakenAsItIs() {
		assertEquals("Bad Gateway", SystemOneErrors.detail("Bad Gateway"));
	}
}
