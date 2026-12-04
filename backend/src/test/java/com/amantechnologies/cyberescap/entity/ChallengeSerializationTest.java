package com.amantechnologies.cyberescap.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

class ChallengeSerializationTest {

	private final ObjectMapper objectMapper = new ObjectMapper();

	@Test
	void expectedAnswerIsNotSerialized() throws Exception {
		Challenge challenge = new Challenge();
		challenge.setExpectedAnswer("do-not-return-this");

		String json = objectMapper.writeValueAsString(challenge);

		assertFalse(json.contains("expectedAnswer"));
		assertFalse(json.contains("do-not-return-this"));
	}
}
