package com.amantechnologies.cyberescap.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(
		name = "challenge_progress",
		uniqueConstraints = @UniqueConstraint(
				name = "uk_challenge_progress_session_challenge",
				columnNames = { "game_session_id", "challenge_id" }))
public class ChallengeProgress {

	public static final int DEFAULT_MAX_ATTEMPTS = 5;

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "game_session_id", nullable = false)
	private GameSession gameSession;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "challenge_id", nullable = false)
	private Challenge challenge;

	@Min(0)
	@Column(name = "attempts_used", nullable = false)
	private int attemptsUsed;

	@Min(1)
	@Column(name = "max_attempts", nullable = false)
	private int maxAttempts = DEFAULT_MAX_ATTEMPTS;

	@Column(name = "hint_used", nullable = false)
	private boolean hintUsed;

	@Min(0)
	@Column(name = "hint_penalty", nullable = false)
	private int hintPenalty;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private ChallengeProgressStatus status;

	@Min(0)
	@Column(name = "awarded_points", nullable = false)
	private int awardedPoints;

	protected ChallengeProgress() {
	}

	public ChallengeProgress(GameSession gameSession, Challenge challenge, ChallengeProgressStatus status) {
		this.gameSession = gameSession;
		this.challenge = challenge;
		this.status = status;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public GameSession getGameSession() {
		return gameSession;
	}

	public void setGameSession(GameSession gameSession) {
		this.gameSession = gameSession;
	}

	public Challenge getChallenge() {
		return challenge;
	}

	public void setChallenge(Challenge challenge) {
		this.challenge = challenge;
	}

	public int getAttemptsUsed() {
		return attemptsUsed;
	}

	public void setAttemptsUsed(int attemptsUsed) {
		this.attemptsUsed = attemptsUsed;
	}

	public int getMaxAttempts() {
		return maxAttempts;
	}

	public void setMaxAttempts(int maxAttempts) {
		this.maxAttempts = maxAttempts;
	}

	public boolean isHintUsed() {
		return hintUsed;
	}

	public void setHintUsed(boolean hintUsed) {
		this.hintUsed = hintUsed;
	}

	public int getHintPenalty() {
		return hintPenalty;
	}

	public void setHintPenalty(int hintPenalty) {
		this.hintPenalty = hintPenalty;
	}

	public ChallengeProgressStatus getStatus() {
		return status;
	}

	public void setStatus(ChallengeProgressStatus status) {
		this.status = status;
	}

	public int getAwardedPoints() {
		return awardedPoints;
	}

	public void setAwardedPoints(int awardedPoints) {
		this.awardedPoints = awardedPoints;
	}
}
