package com.amantechnologies.cyberescap.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record SubmitAnswerRequest(
		@NotNull @Positive Long challengeId,
		@NotBlank @Size(max = 500) String answer) {
}
