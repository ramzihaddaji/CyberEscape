package com.amantechnologies.cyberescap.dto;

public record HintResponse(
		Long challengeId,
		String hint,
		boolean penaltyApplied,
		int penaltyPoints,
		int totalScore,
		boolean hintUsed) {
}
