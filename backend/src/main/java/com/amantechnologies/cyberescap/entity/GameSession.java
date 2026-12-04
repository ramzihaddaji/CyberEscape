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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;

@Entity
@Table(name = "game_sessions")
public class GameSession {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Column(name = "session_code", nullable = false, unique = true, length = 64)
	private String sessionCode;

	@Min(0)
	@Column(nullable = false)
	private int score;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "current_mission_id")
	private Mission currentMission;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "current_challenge_id")
	private Challenge currentChallenge;

	@NotNull
	@Column(name = "started_at", nullable = false, updatable = false)
	private Instant startedAt;

	@Column(name = "completed_at")
	private Instant completedAt;

	@NotNull
	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 20)
	private GameStatus status = GameStatus.IN_PROGRESS;

	@Min(0)
	@Column(nullable = false)
	private int attempts;

	protected GameSession() {
	}

	public GameSession(String sessionCode, Mission currentMission, Challenge currentChallenge) {
		this.sessionCode = sessionCode;
		this.currentMission = currentMission;
		this.currentChallenge = currentChallenge;
	}

	@PrePersist
	void initializeStartedAt() {
		if (startedAt == null) {
			startedAt = Instant.now();
		}
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getSessionCode() {
		return sessionCode;
	}

	public void setSessionCode(String sessionCode) {
		this.sessionCode = sessionCode;
	}

	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}

	public Mission getCurrentMission() {
		return currentMission;
	}

	public void setCurrentMission(Mission currentMission) {
		this.currentMission = currentMission;
	}

	public Challenge getCurrentChallenge() {
		return currentChallenge;
	}

	public void setCurrentChallenge(Challenge currentChallenge) {
		this.currentChallenge = currentChallenge;
	}

	public Instant getStartedAt() {
		return startedAt;
	}

	public void setStartedAt(Instant startedAt) {
		this.startedAt = startedAt;
	}

	public Instant getCompletedAt() {
		return completedAt;
	}

	public void setCompletedAt(Instant completedAt) {
		this.completedAt = completedAt;
	}

	public GameStatus getStatus() {
		return status;
	}

	public void setStatus(GameStatus status) {
		this.status = status;
	}

	public int getAttempts() {
		return attempts;
	}

	public void setAttempts(int attempts) {
		this.attempts = attempts;
	}
}
