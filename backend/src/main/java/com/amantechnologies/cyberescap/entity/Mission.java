package com.amantechnologies.cyberescap.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

@Entity
@Table(
		name = "missions",
		uniqueConstraints = @UniqueConstraint(name = "uk_mission_order_index", columnNames = "order_index"))
public class Mission {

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
	@Column(nullable = false, length = 80)
	private String category;

	@NotBlank
	@Column(nullable = false, length = 40)
	private String difficulty;

	@Positive
	@Column(name = "order_index", nullable = false)
	private Integer orderIndex;

	protected Mission() {
	}

	public Mission(String title, String description, String category, String difficulty, Integer orderIndex) {
		this.title = title;
		this.description = description;
		this.category = category;
		this.difficulty = difficulty;
		this.orderIndex = orderIndex;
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

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getDifficulty() {
		return difficulty;
	}

	public void setDifficulty(String difficulty) {
		this.difficulty = difficulty;
	}

	public Integer getOrderIndex() {
		return orderIndex;
	}

	public void setOrderIndex(Integer orderIndex) {
		this.orderIndex = orderIndex;
	}
}
