package com.amantechnologies.cyberescap.controller;

import com.amantechnologies.cyberescap.dto.AnswerResponse;
import com.amantechnologies.cyberescap.dto.GameResultResponse;
import com.amantechnologies.cyberescap.dto.GameStateResponse;
import com.amantechnologies.cyberescap.dto.HintRequest;
import com.amantechnologies.cyberescap.dto.HintResponse;
import com.amantechnologies.cyberescap.dto.SubmitAnswerRequest;
import com.amantechnologies.cyberescap.service.GameSessionService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/game")
public class GameController {

	private static final String SESSION_CODE_PATTERN =
			"^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$";

	private final GameSessionService gameSessionService;

	public GameController(GameSessionService gameSessionService) {
		this.gameSessionService = gameSessionService;
	}

	@PostMapping("/start")
	@ResponseStatus(HttpStatus.CREATED)
	public GameStateResponse startGame() {
		return gameSessionService.startGame();
	}

	@GetMapping("/{sessionCode}")
	public GameStateResponse getGame(
			@PathVariable @Pattern(regexp = SESSION_CODE_PATTERN) String sessionCode) {
		return gameSessionService.getGame(sessionCode);
	}

	@PostMapping("/{sessionCode}/answer")
	public AnswerResponse submitAnswer(
			@PathVariable @Pattern(regexp = SESSION_CODE_PATTERN) String sessionCode,
			@Valid @RequestBody SubmitAnswerRequest request) {
		return gameSessionService.submitAnswer(sessionCode, request);
	}

	@PostMapping("/{sessionCode}/hint")
	public HintResponse getHint(
			@PathVariable @Pattern(regexp = SESSION_CODE_PATTERN) String sessionCode,
			@Valid @RequestBody HintRequest request) {
		return gameSessionService.getHint(sessionCode, request.challengeId());
	}

	@GetMapping("/{sessionCode}/result")
	public GameResultResponse getResult(
			@PathVariable @Pattern(regexp = SESSION_CODE_PATTERN) String sessionCode) {
		return gameSessionService.getResult(sessionCode);
	}
}
