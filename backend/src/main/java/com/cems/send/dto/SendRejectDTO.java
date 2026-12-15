package com.cems.send.dto;

import jakarta.validation.constraints.*;
public record SendRejectDTO(@NotBlank String reason, @NotNull Boolean physicalReceived, @NotNull Boolean parcelReturned) {}
