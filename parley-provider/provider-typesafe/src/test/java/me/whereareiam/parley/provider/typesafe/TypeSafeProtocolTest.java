package me.whereareiam.parley.provider.typesafe;

import me.whereareiam.parley.model.provider.ProviderSettings;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class TypeSafeProtocolTest {
	private final TypeSafeProtocol protocol = new TypeSafeProtocol();

	@Test
	void aJudge_IsBuiltForTheProvidersKey() {
		ProviderSettings settings = ProviderSettings.builder().name("typesafe").protocol(protocol.name()).key("test-key").build();

		assertInstanceOf(SystemOneJudge.class, protocol.judge(settings, "jev-latest"));
		assertEquals("typesafe", protocol.name());
	}
}
