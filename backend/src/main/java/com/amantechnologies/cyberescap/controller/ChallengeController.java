package com.amantechnologies.cyberescap.controller;

import com.amantechnologies.cyberescap.dto.ChallengeResponse;
import com.amantechnologies.cyberescap.exception.ResourceNotFoundException;
import com.amantechnologies.cyberescap.service.ChallengeService;
import com.amantechnologies.cyberescap.service.MissionService;
import jakarta.validation.constraints.Positive;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/challenges")
public class ChallengeController {

	private final ChallengeService challengeService;
	private final MissionService missionService;

	public ChallengeController(ChallengeService challengeService, MissionService missionService) {
		this.challengeService = challengeService;
		this.missionService = missionService;
	}

	@GetMapping("/mission/{missionId}")
	public List<ChallengeResponse> findByMissionId(@PathVariable @Positive Long missionId) {
		if (missionService.findById(missionId).isEmpty()) {
			throw new ResourceNotFoundException("Mission not found.");
		}
		return challengeService.findByMissionId(missionId).stream().map(ChallengeResponse::from).toList();
	}
}
