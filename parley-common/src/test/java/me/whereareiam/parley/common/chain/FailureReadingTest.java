package me.whereareiam.parley.common.chain;

import dev.langchain4j.exception.HttpException;
import dev.langchain4j.exception.InternalServerException;
import dev.langchain4j.exception.TimeoutException;
import me.whereareiam.parley.type.FailureKind;
import org.junit.jupiter.api.Test;

import java.net.ConnectException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FailureReadingTest {
	private static final List<String> MARKERS = List.of("credit balance", "insufficient_quota");

	@Test
	void statuses_AreReadAsTheirKinds() {
		assertEquals(FailureKind.BAD_KEY, kind(401, "unauthorized"));
		assertEquals(FailureKind.BAD_KEY, kind(403, "forbidden"));
		assertEquals(FailureKind.MISSING_MODEL, kind(404, "model not found"));
		assertEquals(FailureKind.RATE_LIMITED, kind(429, "slow down"));
		assertEquals(FailureKind.DOWN, kind(529, "overloaded"));
		assertEquals(FailureKind.DOWN, kind(408, "timeout"));
		assertEquals(FailureKind.BAD_REQUEST, kind(400, "bad"));
	}

	@Test
	void aBalanceThatRanOut_IsReadFromTheStatusOrTheProvidersWords() {
		assertEquals(FailureKind.OUT_OF_BALANCE, kind(402, "payment required"));
		assertEquals(FailureKind.OUT_OF_BALANCE, kind(400, "Your Credit Balance is too low"));
		assertEquals(FailureKind.OUT_OF_BALANCE, kind(429, "{\"code\":\"insufficient_quota\"}"));
	}

	@Test
	void aMappedException_IsReadFromTheHttpFailureBeneathIt() {
		InternalServerException mapped = new InternalServerException(new HttpException(500, "boom"));

		assertEquals(FailureKind.DOWN, FailureReading.read(mapped, MARKERS).getKind());
	}

	@Test
	void aFailureWithoutAStatus_IsReadAsDown() {
		TimeoutException timeout = new TimeoutException(new ConnectException("refused"));

		assertEquals(FailureKind.DOWN, FailureReading.read(timeout, MARKERS).getKind());
		assertEquals("ConnectException: refused", FailureReading.read(timeout, MARKERS).getDetail());
	}

	private static FailureKind kind(int status, String body) {
		return FailureReading.read(new HttpException(status, body), MARKERS).getKind();
	}
}
