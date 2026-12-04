package com.amantechnologies.cyberescap.dto;

import com.amantechnologies.cyberescap.entity.Challenge;

public record ChallengeResponse(Long id, String title, String description, String question, int points) {

	public static ChallengeResponse from(Challenge challenge) {
		return new ChallengeResponse(
				challenge.getId(),
				challenge.getTitle(),
				challenge.getDescription(),
				challenge.getQuestion(),
				challenge.getPoints());
	}
}
