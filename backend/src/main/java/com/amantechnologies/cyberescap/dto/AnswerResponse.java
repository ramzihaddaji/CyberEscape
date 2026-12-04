package com.amantechnologies.cyberescap.dto;

import com.amantechnologies.cyberescap.entity.ChallengeProgressStatus;
import com.amantechnologies.cyberescap.entity.GameStatus;

public record AnswerResponse(
		boolean correct,
		String message,
		ChallengeProgressStatus challengeStatus,
		int attemptsUsed,
		int maxAttempts,
		int attemptsRemaining,
		int pointsAwarded,
		int totalScore,
		GameStatus gameStatus,
		Long currentMissionId,
		Long currentChallengeId) {
}
