package me.whereareiam.parley.feature.profile.model;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ProfileTest {
	@Test
	void theFacts_KeepTheirOrderAndCannotChange() {
		Map<String, String> facts = new LinkedHashMap<>();
		facts.put("languages", "Russian");
		facts.put("joined", "8 months ago");

		Profile profile = new Profile("Ann", facts);
		facts.put("roles", "Builder");

		assertEquals(List.of("languages", "joined"), List.copyOf(profile.getFacts().keySet()));
		assertThrows(UnsupportedOperationException.class, () -> profile.getFacts().put("roles", "Builder"));
	}
}
