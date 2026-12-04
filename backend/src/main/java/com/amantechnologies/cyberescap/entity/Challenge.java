package com.amantechnologies.cyberescap.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "challenges")
public class Challenge {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotBlank
	@Column(nullable = false, length = 150)
	private String title;

	@NotBlank
	@Column(nullable = false, columnDefinition = "TEXT")
	private String description;

	@NotBlank
	@Column(nullable = false, columnDefinition = "TEXT")
	private String question;

	@NotBlank
	@Column(name = "expected_answer", nullable = false, length = 500)
	private String expectedAnswer;

	@NotBlank
	@Column(nullable = false, columnDefinition = "TEXT")
	private String explanation;

	@Min(0)
	@Column(nullable = false)
	private int points;

	@NotBlank
	@Column(nullable = false, columnDefinition = "TEXT")
	private String hint;

	@NotNull
	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "mission_id", nullable = false)
	private Mission mission;

	protected Challenge() {
	}

	public Challenge(
			String title,
			String description,
			String question,
			String expectedAnswer,
			String explanation,
			int points,
			String hint,
			Mission mission) {
		this.title = title;
		this.description = description;
		this.question = question;
		this.expectedAnswer = expectedAnswer;
		this.explanation = explanation;
		this.points = points;
		this.hint = hint;
		this.mission = mission;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getQuestion() {
		return question;
	}

	public void setQuestion(String question) {
		this.question = question;
	}

	@JsonIgnore
	public String getExpectedAnswer() {
		return expectedAnswer;
	}

	public void setExpectedAnswer(String expectedAnswer) {
		this.expectedAnswer = expectedAnswer;
	}

	public String getExplanation() {
		return explanation;
	}

	public void setExplanation(String explanation) {
		this.explanation = explanation;
	}

	public int getPoints() {
		return points;
	}

	public void setPoints(int points) {
		this.points = points;
	}

	public String getHint() {
		return hint;
	}

	public void setHint(String hint) {
		this.hint = hint;
	}

	public Mission getMission() {
		return mission;
	}

	public void setMission(Mission mission) {
		this.mission = mission;
	}
}
