package com.amantechnologies.cyberescap.controller;

import com.amantechnologies.cyberescap.dto.MissionResponse;
import com.amantechnologies.cyberescap.exception.ResourceNotFoundException;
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
@RequestMapping("/api/missions")
public class MissionController {

	private final MissionService missionService;

	public MissionController(MissionService missionService) {
		this.missionService = missionService;
	}

	@GetMapping
	public List<MissionResponse> findAll() {
		return missionService.findAllOrdered().stream().map(MissionResponse::from).toList();
	}

	@GetMapping("/{id}")
	public MissionResponse findById(@PathVariable @Positive Long id) {
		return missionService.findById(id)
				.map(MissionResponse::from)
				.orElseThrow(() -> new ResourceNotFoundException("Mission not found."));
	}
}
