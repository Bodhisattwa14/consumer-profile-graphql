package com.example.consumerprofile.dto;

import jakarta.validation.constraints.NotBlank;

public record MnRDetailInput(
        @NotBlank String value
) {
}
