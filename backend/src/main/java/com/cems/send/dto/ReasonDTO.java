package com.cems.send.dto;

import jakarta.validation.constraints.*;
public record ReasonDTO(@NotBlank String reason) {}
