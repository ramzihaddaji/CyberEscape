package com.amantechnologies.cyberescap.dto;

import com.amantechnologies.cyberescap.entity.Mission;

public record MissionResponse(
		Long id,
		String title,
		String description,
		String category,
		String difficulty,
		int orderIndex) {

	public static MissionResponse from(Mission mission) {
		return new MissionResponse(
				mission.getId(),
				mission.getTitle(),
				mission.getDescription(),
				mission.getCategory(),
				mission.getDifficulty(),
				mission.getOrderIndex());
	}
}
