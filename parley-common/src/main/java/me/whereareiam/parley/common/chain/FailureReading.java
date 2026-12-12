package me.whereareiam.parley.common.chain;

import dev.langchain4j.exception.HttpException;
import dev.langchain4j.exception.LangChain4jException;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import me.whereareiam.parley.model.provider.Failure;
import me.whereareiam.parley.type.FailureKind;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Reads why a model failed from what LangChain4j threw: the HTTP status, and the provider's words for a balance that
 * ran out, which no provider gives a status of its own (the Claude API answers 402 or 400, OpenAI-compatible APIs
 * 429 with {@code insufficient_quota}).
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
final class FailureReading {
	/**
	 * Reads a failure.
	 *
	 * @param exception      what the model threw
	 * @param balanceMarkers words in the body, in lower case, that mean the balance ran out
	 * @return the failure
	 */
	static @NotNull Failure read(@NotNull LangChain4jException exception, @NotNull List<String> balanceMarkers) {
		HttpException http = http(exception);
		if (http == null) return Failure.of(FailureKind.DOWN, describe(exception));

		String body = Objects.requireNonNullElse(http.getMessage(), "");

		return Failure.of(kind(http.statusCode(), body.toLowerCase(Locale.ROOT), balanceMarkers), http.statusCode() + " " + body);
	}

	private static FailureKind kind(int status, String body, List<String> balanceMarkers) {
		if (status == 402 || balanceMarkers.stream().anyMatch(body::contains)) return FailureKind.OUT_OF_BALANCE;

		return switch (status) {
			case 401, 403 -> FailureKind.BAD_KEY;
			case 404 -> FailureKind.MISSING_MODEL;
			case 408 -> FailureKind.DOWN;
			case 429 -> FailureKind.RATE_LIMITED;
			default -> status >= 500 ? FailureKind.DOWN : FailureKind.BAD_REQUEST;
		};
	}

	private static HttpException http(Throwable exception) {
		for (Throwable cause = exception; cause != null; cause = cause.getCause())
			if (cause instanceof HttpException http) return http;

		return null;
	}

	private static String describe(Throwable exception) {
		Throwable root = exception;
		while (root.getCause() != null)
			root = root.getCause();

		return root.getClass().getSimpleName() + ": " + root.getMessage();
	}
}
