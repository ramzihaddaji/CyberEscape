package com.amantechnologies.cyberescap.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record HintRequest(@NotNull @Positive Long challengeId) {
}
