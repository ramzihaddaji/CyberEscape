package com.amantechnologies.cyberescap.service;

import com.amantechnologies.cyberescap.dto.AnswerResponse;
import com.amantechnologies.cyberescap.dto.ChallengeResponse;
import com.amantechnologies.cyberescap.dto.GameResultResponse;
import com.amantechnologies.cyberescap.dto.GameStateResponse;
import com.amantechnologies.cyberescap.dto.HintResponse;
import com.amantechnologies.cyberescap.dto.MissionResponse;
import com.amantechnologies.cyberescap.dto.SubmitAnswerRequest;
import com.amantechnologies.cyberescap.entity.Attempt;
import com.amantechnologies.cyberescap.entity.Challenge;
import com.amantechnologies.cyberescap.entity.ChallengeProgress;
import com.amantechnologies.cyberescap.entity.ChallengeProgressStatus;
import com.amantechnologies.cyberescap.entity.GameSession;
import com.amantechnologies.cyberescap.entity.GameStatus;
import com.amantechnologies.cyberescap.exception.GameRuleException;
import com.amantechnologies.cyberescap.exception.ResourceNotFoundException;
import com.amantechnologies.cyberescap.repository.AttemptRepository;
import com.amantechnologies.cyberescap.repository.ChallengeProgressRepository;
import com.amantechnologies.cyberescap.repository.ChallengeRepository;
import com.amantechnologies.cyberescap.repository.GameSessionRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GameSessionService {

	private static final double HINT_PENALTY_RATE = 0.25d;

	private final AttemptRepository attemptRepository;
	private final ChallengeProgressRepository challengeProgressRepository;
	private final ChallengeRepository challengeRepository;
	private final GameSessionRepository gameSessionRepository;

	public GameSessionService(
			AttemptRepository attemptRepository,
			ChallengeProgressRepository challengeProgressRepository,
			ChallengeRepository challengeRepository,
			GameSessionRepository gameSessionRepository) {
		this.attemptRepository = attemptRepository;
		this.challengeProgressRepository = challengeProgressRepository;
		this.challengeRepository = challengeRepository;
		this.gameSessionRepository = gameSessionRepository;
	}

	@Transactional
	public GameStateResponse startGame() {
		List<Challenge> challenges = challengeRepository.findAllOrderedByMission();
		if (challenges.isEmpty()) {
			throw new GameRuleException(HttpStatus.CONFLICT, "No challenges are configured yet.");
		}

		Challenge firstChallenge = challenges.get(0);
		GameSession session = gameSessionRepository.save(new GameSession(
				UUID.randomUUID().toString(),
				firstChallenge.getMission(),
				firstChallenge));

		List<ChallengeProgress> progressRecords = new ArrayList<>(challenges.size());
		for (int index = 0; index < challenges.size(); index++) {
			ChallengeProgressStatus status = index == 0
					? ChallengeProgressStatus.IN_PROGRESS
					: ChallengeProgressStatus.LOCKED;
			progressRecords.add(new ChallengeProgress(session, challenges.get(index), status));
		}
		challengeProgressRepository.saveAll(progressRecords);

		return toGameState(session, progressRecords.get(0));
	}

	public GameStateResponse getGame(String sessionCode) {
		GameSession session = findSession(sessionCode);
		ChallengeProgress progress = findProgress(session, requireCurrentChallenge(session));
		return toGameState(session, progress);
	}

	@Transactional
	public AnswerResponse submitAnswer(String sessionCode, SubmitAnswerRequest request) {
		GameSession session = lockSession(sessionCode);
		ensureGameInProgress(session);
		Challenge challenge = requireCurrentChallenge(session);
		if (!challenge.getId().equals(request.challengeId())) {
			throw new GameRuleException(HttpStatus.CONFLICT, "This challenge is not the active challenge.");
		}
		ChallengeProgress progress = findProgress(session, challenge);
		if (progress.getStatus() != ChallengeProgressStatus.IN_PROGRESS) {
			throw new GameRuleException(HttpStatus.CONFLICT, "This challenge is no longer accepting answers.");
		}
		if (progress.getAttemptsUsed() >= progress.getMaxAttempts()) {
			throw new GameRuleException(HttpStatus.CONFLICT, "The maximum number of attempts has been reached.");
		}

		String submittedAnswer = request.answer().strip();
		boolean correct = challenge.getExpectedAnswer().strip().equalsIgnoreCase(submittedAnswer);
		progress.setAttemptsUsed(progress.getAttemptsUsed() + 1);
		session.setAttempts(session.getAttempts() + 1);
		attemptRepository.save(new Attempt(submittedAnswer, correct, challenge, session));

		int pointsAwarded = 0;
		if (correct) {
			progress.setStatus(ChallengeProgressStatus.COMPLETED);
			pointsAwarded = Math.max(0, challenge.getPoints() - progress.getHintPenalty());
			progress.setAwardedPoints(pointsAwarded);
			session.setScore(session.getScore() + pointsAwarded);
			advanceToNextChallenge(session);
		} else if (progress.getAttemptsUsed() == progress.getMaxAttempts()) {
			progress.setStatus(ChallengeProgressStatus.FAILED);
			session.setStatus(GameStatus.FAILED);
			session.setCompletedAt(Instant.now());
		}

		challengeProgressRepository.save(progress);
		gameSessionRepository.save(session);

		String message = correct
				? "Correct answer."
				: progress.getStatus() == ChallengeProgressStatus.FAILED
						? "Incorrect answer. The challenge has failed."
						: "Incorrect answer.";
		return new AnswerResponse(
				correct,
				message,
				progress.getStatus(),
				progress.getAttemptsUsed(),
				progress.getMaxAttempts(),
				Math.max(0, progress.getMaxAttempts() - progress.getAttemptsUsed()),
				pointsAwarded,
				session.getScore(),
				session.getStatus(),
				session.getCurrentMission() == null ? null : session.getCurrentMission().getId(),
				session.getCurrentChallenge() == null ? null : session.getCurrentChallenge().getId());
	}

	@Transactional
	public HintResponse getHint(String sessionCode, Long challengeId) {
		GameSession session = lockSession(sessionCode);
		ChallengeProgress progress = challengeProgressRepository
				.findByGameSession_IdAndChallenge_Id(session.getId(), challengeId)
				.orElseThrow(() -> new ResourceNotFoundException("Challenge not found for this game session."));
		if (progress.getStatus() == ChallengeProgressStatus.LOCKED) {
			throw new GameRuleException(HttpStatus.CONFLICT, "This challenge is still locked.");
		}

		boolean penaltyApplied = !progress.isHintUsed();
		int penaltyPoints = 0;
		if (penaltyApplied) {
			progress.setHintUsed(true);
			penaltyPoints = (int) Math.round(progress.getChallenge().getPoints() * HINT_PENALTY_RATE);
			penaltyPoints = Math.min(progress.getChallenge().getPoints(), penaltyPoints);
			progress.setHintPenalty(penaltyPoints);

			if (progress.getStatus() == ChallengeProgressStatus.COMPLETED) {
				int updatedAward = Math.max(0, progress.getChallenge().getPoints() - penaltyPoints);
				int scoreDeduction = progress.getAwardedPoints() - updatedAward;
				progress.setAwardedPoints(updatedAward);
				session.setScore(Math.max(0, session.getScore() - scoreDeduction));
				gameSessionRepository.save(session);
			}
			challengeProgressRepository.save(progress);
		}

		return new HintResponse(
				challengeId,
				progress.getChallenge().getHint(),
				penaltyApplied,
				penaltyPoints,
				session.getScore(),
				progress.isHintUsed());
	}

	public GameResultResponse getResult(String sessionCode) {
		GameSession session = findSession(sessionCode);
		if (session.getStatus() == GameStatus.IN_PROGRESS) {
			throw new GameRuleException(HttpStatus.CONFLICT, "The game is still in progress.");
		}

		List<ChallengeProgress> progressRecords = new ArrayList<>(
				challengeProgressRepository.findAllByGameSession_Id(session.getId()));
		int completedChallenges = (int) progressRecords.stream()
				.filter(progress -> progress.getStatus() == ChallengeProgressStatus.COMPLETED)
				.count();
		Instant completedAt = session.getCompletedAt();
		long elapsedSeconds = Duration.between(session.getStartedAt(), completedAt).getSeconds();

		return new GameResultResponse(
				session.getSessionCode(),
				session.getStatus(),
				session.getScore(),
				session.getAttempts(),
				completedChallenges,
				progressRecords.size(),
				elapsedSeconds,
				session.getStartedAt(),
				completedAt);
	}

	private void advanceToNextChallenge(GameSession session) {
		List<ChallengeProgress> progressRecords = new ArrayList<>(
				challengeProgressRepository.findAllByGameSession_Id(session.getId()));
		progressRecords.sort(Comparator
				.comparing((ChallengeProgress progress) -> progress.getChallenge().getMission().getOrderIndex())
				.thenComparing(progress -> progress.getChallenge().getId()));

		ChallengeProgress nextProgress = progressRecords.stream()
				.filter(progress -> progress.getStatus() == ChallengeProgressStatus.LOCKED)
				.findFirst()
				.orElse(null);
		if (nextProgress == null) {
			session.setStatus(GameStatus.COMPLETED);
			session.setCompletedAt(Instant.now());
			return;
		}

		nextProgress.setStatus(ChallengeProgressStatus.IN_PROGRESS);
		session.setCurrentMission(nextProgress.getChallenge().getMission());
		session.setCurrentChallenge(nextProgress.getChallenge());
		challengeProgressRepository.save(nextProgress);
	}

	private GameStateResponse toGameState(GameSession session, ChallengeProgress progress) {
		Challenge currentChallenge = progress.getChallenge();
		return new GameStateResponse(
				session.getSessionCode(),
				session.getScore(),
				session.getAttempts(),
				session.getStatus(),
				session.getStartedAt(),
				session.getCompletedAt(),
				MissionResponse.from(currentChallenge.getMission()),
				ChallengeResponse.from(currentChallenge),
				progress.getStatus(),
				progress.getAttemptsUsed(),
				progress.getMaxAttempts(),
				Math.max(0, progress.getMaxAttempts() - progress.getAttemptsUsed()),
				progress.isHintUsed(),
				progress.getHintPenalty(),
				progress.getAwardedPoints());
	}

	private GameSession findSession(String sessionCode) {
		return gameSessionRepository.findBySessionCode(sessionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Game session not found."));
	}

	private GameSession lockSession(String sessionCode) {
		return gameSessionRepository.findBySessionCodeForUpdate(sessionCode)
				.orElseThrow(() -> new ResourceNotFoundException("Game session not found."));
	}

	private Challenge requireCurrentChallenge(GameSession session) {
		if (session.getCurrentChallenge() == null) {
			throw new GameRuleException(HttpStatus.CONFLICT, "The game session has no current challenge.");
		}
		return session.getCurrentChallenge();
	}

	private ChallengeProgress findProgress(GameSession session, Challenge challenge) {
		return challengeProgressRepository
				.findByGameSession_IdAndChallenge_Id(session.getId(), challenge.getId())
				.orElseThrow(() -> new ResourceNotFoundException("Challenge progress not found."));
	}

	private void ensureGameInProgress(GameSession session) {
		if (session.getStatus() != GameStatus.IN_PROGRESS) {
			throw new GameRuleException(HttpStatus.CONFLICT, "This game session is no longer accepting answers.");
		}
	}
}
