package com.amantechnologies.cyberescap.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.amantechnologies.cyberescap.dto.AnswerResponse;
import com.amantechnologies.cyberescap.dto.GameStateResponse;
import com.amantechnologies.cyberescap.dto.HintResponse;
import com.amantechnologies.cyberescap.dto.SubmitAnswerRequest;
import com.amantechnologies.cyberescap.entity.Attempt;
import com.amantechnologies.cyberescap.entity.Challenge;
import com.amantechnologies.cyberescap.entity.ChallengeProgress;
import com.amantechnologies.cyberescap.entity.ChallengeProgressStatus;
import com.amantechnologies.cyberescap.entity.GameSession;
import com.amantechnologies.cyberescap.entity.GameStatus;
import com.amantechnologies.cyberescap.entity.Mission;
import com.amantechnologies.cyberescap.exception.GameRuleException;
import com.amantechnologies.cyberescap.repository.AttemptRepository;
import com.amantechnologies.cyberescap.repository.ChallengeProgressRepository;
import com.amantechnologies.cyberescap.repository.ChallengeRepository;
import com.amantechnologies.cyberescap.repository.GameSessionRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class GameSessionServiceTest {

	private static final String SESSION_CODE = "ce613799-637b-4bfc-bcbc-9a8391aa9232";
	private static final long SESSION_ID = 1L;
	private static final long CHALLENGE_ID = 10L;

	@Mock
	private AttemptRepository attemptRepository;

	@Mock
	private ChallengeProgressRepository challengeProgressRepository;

	@Mock
	private ChallengeRepository challengeRepository;

	@Mock
	private GameSessionRepository gameSessionRepository;

	@InjectMocks
	private GameSessionService gameSessionService;

	private Mission mission;
	private Challenge challenge;
	private GameSession session;
	private ChallengeProgress progress;

	@BeforeEach
	void setUp() {
		mission = new Mission("Web Security", "Mission description", "WEB SECURITY", "EASY", 1);
		mission.setId(1L);
		challenge = new Challenge(
				"SQL Injection",
				"Challenge description",
				"Find the vulnerability.",
				"prepared statement",
				"Use parameterized queries.",
				100,
				"Do not concatenate user input into SQL.",
				mission);
		challenge.setId(CHALLENGE_ID);
		session = new GameSession(SESSION_CODE, mission, challenge);
		session.setId(SESSION_ID);
		progress = new ChallengeProgress(session, challenge, ChallengeProgressStatus.IN_PROGRESS);

	}

	private void stubProgressLookup() {
		stubSessionLock();
		when(challengeProgressRepository.findByGameSession_IdAndChallenge_Id(SESSION_ID, CHALLENGE_ID))
				.thenReturn(Optional.of(progress));
	}

	private void stubSessionLock() {
		when(gameSessionRepository.findBySessionCodeForUpdate(SESSION_CODE)).thenReturn(Optional.of(session));
	}

	@Test
	void startGameCreatesSessionWithFiveAttemptsPerChallenge() {
		Mission nextMission = new Mission("Cryptography", "Next mission", "CRYPTOGRAPHY", "MEDIUM", 2);
		nextMission.setId(2L);
		Challenge nextChallenge = new Challenge(
				"Caesar cipher",
				"Next challenge",
				"Decrypt the message.",
				"secret",
				"Explanation",
				100,
				"Hint",
				nextMission);
		nextChallenge.setId(11L);
		when(challengeRepository.findAllOrderedByMission()).thenReturn(List.of(challenge, nextChallenge));
		when(gameSessionRepository.save(any(GameSession.class))).thenAnswer(invocation -> {
			GameSession savedSession = invocation.getArgument(0);
			savedSession.setId(SESSION_ID);
			savedSession.setStartedAt(Instant.now());
			return savedSession;
		});

		GameStateResponse response = gameSessionService.startGame();

		assertEquals(GameStatus.IN_PROGRESS, response.status());
		assertEquals(SESSION_ID, response.currentMission().id());
		assertEquals(CHALLENGE_ID, response.currentChallenge().id());
		assertEquals(5, response.maxAttempts());
		assertEquals(5, response.attemptsRemaining());
	}

	@Test
	void correctAnswerCompletesChallengeAndAwardsPoints() {
		stubProgressLookup();
		when(challengeProgressRepository.findAllByGameSession_Id(SESSION_ID)).thenReturn(List.of(progress));

		AnswerResponse response = gameSessionService.submitAnswer(
				SESSION_CODE,
				new SubmitAnswerRequest(CHALLENGE_ID, " PREPARED STATEMENT "));

		assertTrue(response.correct());
		assertEquals(100, response.pointsAwarded());
		assertEquals(100, response.totalScore());
		assertEquals(ChallengeProgressStatus.COMPLETED, progress.getStatus());
		assertEquals(GameStatus.COMPLETED, session.getStatus());
		verify(attemptRepository).save(any(Attempt.class));
	}

	@Test
	void correctAnswerUnlocksTheNextChallenge() {
		stubProgressLookup();
		Mission nextMission = new Mission("Cryptography", "Next mission", "CRYPTOGRAPHY", "MEDIUM", 2);
		nextMission.setId(2L);
		Challenge nextChallenge = new Challenge(
				"Caesar cipher",
				"Next challenge",
				"Decrypt the message.",
				"secret",
				"Explanation",
				100,
				"Hint",
				nextMission);
		nextChallenge.setId(11L);
		ChallengeProgress nextProgress = new ChallengeProgress(
				session,
				nextChallenge,
				ChallengeProgressStatus.LOCKED);
		when(challengeProgressRepository.findAllByGameSession_Id(SESSION_ID))
				.thenReturn(List.of(progress, nextProgress));

		AnswerResponse response = gameSessionService.submitAnswer(
				SESSION_CODE,
				new SubmitAnswerRequest(CHALLENGE_ID, "prepared statement"));

		assertTrue(response.correct());
		assertEquals(GameStatus.IN_PROGRESS, response.gameStatus());
		assertEquals(2L, response.currentMissionId());
		assertEquals(11L, response.currentChallengeId());
		assertEquals(ChallengeProgressStatus.IN_PROGRESS, nextProgress.getStatus());
	}

	@Test
	void incorrectAnswerConsumesAttemptAndReturnsRemainingAttempts() {
		stubProgressLookup();
		AnswerResponse response = gameSessionService.submitAnswer(
				SESSION_CODE,
				new SubmitAnswerRequest(CHALLENGE_ID, "wrong"));

		assertFalse(response.correct());
		assertEquals(1, response.attemptsUsed());
		assertEquals(4, response.attemptsRemaining());
		assertEquals(ChallengeProgressStatus.IN_PROGRESS, progress.getStatus());
		assertEquals(1, session.getAttempts());
		verify(attemptRepository).save(any(Attempt.class));
	}

	@Test
	void fifthIncorrectAnswerFailsChallengeAndSession() {
		stubProgressLookup();
		progress.setAttemptsUsed(4);

		AnswerResponse response = gameSessionService.submitAnswer(
				SESSION_CODE,
				new SubmitAnswerRequest(CHALLENGE_ID, "wrong"));

		assertFalse(response.correct());
		assertEquals(5, response.attemptsUsed());
		assertEquals(0, response.attemptsRemaining());
		assertEquals(ChallengeProgressStatus.FAILED, response.challengeStatus());
		assertEquals(GameStatus.FAILED, response.gameStatus());
		assertEquals(ChallengeProgressStatus.FAILED, progress.getStatus());
	}

	@Test
	void sixthAnswerIsRejectedWithoutSavingAnAttempt() {
		stubSessionLock();
		progress.setAttemptsUsed(5);
		progress.setStatus(ChallengeProgressStatus.FAILED);
		session.setStatus(GameStatus.FAILED);
		session.setAttempts(5);

		assertThrows(
				GameRuleException.class,
				() -> gameSessionService.submitAnswer(
						SESSION_CODE,
						new SubmitAnswerRequest(CHALLENGE_ID, "wrong")));

		verify(attemptRepository, never()).save(any(Attempt.class));
		assertEquals(5, session.getAttempts());
	}

	@Test
	void firstHintAppliesTwentyFivePercentPenalty() {
		stubProgressLookup();
		HintResponse response = gameSessionService.getHint(SESSION_CODE, CHALLENGE_ID);

		assertTrue(response.penaltyApplied());
		assertEquals(25, response.penaltyPoints());
		assertEquals(0, response.totalScore());
		assertTrue(response.hintUsed());
		assertEquals(25, progress.getHintPenalty());
	}

	@Test
	void repeatedHintDoesNotApplyAnotherPenalty() {
		stubProgressLookup();
		gameSessionService.getHint(SESSION_CODE, CHALLENGE_ID);

		HintResponse response = gameSessionService.getHint(SESSION_CODE, CHALLENGE_ID);

		assertFalse(response.penaltyApplied());
		assertEquals(0, response.penaltyPoints());
		assertTrue(response.hintUsed());
		assertEquals(25, progress.getHintPenalty());
	}

	@Test
	void correctAnswerAfterHintAwardsReducedPoints() {
		stubProgressLookup();
		gameSessionService.getHint(SESSION_CODE, CHALLENGE_ID);
		when(challengeProgressRepository.findAllByGameSession_Id(SESSION_ID)).thenReturn(List.of(progress));

		AnswerResponse response = gameSessionService.submitAnswer(
				SESSION_CODE,
				new SubmitAnswerRequest(CHALLENGE_ID, "prepared statement"));

		assertTrue(response.correct());
		assertEquals(75, response.pointsAwarded());
		assertEquals(75, response.totalScore());
		assertEquals(75, progress.getAwardedPoints());
	}

	@Test
	void completedChallengeCannotBeAnsweredAgainAfterProgression() {
		stubSessionLock();
		Challenge nextChallenge = new Challenge(
				"Cryptography",
				"Next challenge",
				"Decrypt the message.",
				"secret",
				"Explanation",
				100,
				"Hint",
				mission);
		nextChallenge.setId(11L);
		session.setCurrentChallenge(nextChallenge);

		assertThrows(
				GameRuleException.class,
				() -> gameSessionService.submitAnswer(
						SESSION_CODE,
						new SubmitAnswerRequest(CHALLENGE_ID, "prepared statement")));

		verify(attemptRepository, never()).save(any(Attempt.class));
	}
}
