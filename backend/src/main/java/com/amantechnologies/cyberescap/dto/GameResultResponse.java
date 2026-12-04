package com.amantechnologies.cyberescap.dto;

import com.amantechnologies.cyberescap.entity.GameStatus;
import java.time.Instant;

public record GameResultResponse(
		String sessionCode,
		GameStatus status,
		int score,
		int totalAttempts,
		int completedChallenges,
		int totalChallenges,
		long elapsedSeconds,
		Instant startedAt,
		Instant completedAt) {
}
