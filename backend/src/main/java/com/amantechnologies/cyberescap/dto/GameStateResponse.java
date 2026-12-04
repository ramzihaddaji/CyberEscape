package com.amantechnologies.cyberescap.dto;

import com.amantechnologies.cyberescap.entity.ChallengeProgressStatus;
import com.amantechnologies.cyberescap.entity.GameStatus;
import java.time.Instant;

public record GameStateResponse(
		String sessionCode,
		int score,
		int attempts,
		GameStatus status,
		Instant startedAt,
		Instant completedAt,
		MissionResponse currentMission,
		ChallengeResponse currentChallenge,
		ChallengeProgressStatus challengeStatus,
		int attemptsUsed,
		int maxAttempts,
		int attemptsRemaining,
		boolean hintUsed,
		int hintPenalty,
		int awardedPoints) {
}
