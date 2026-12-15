package com.cems.exception.dto;
import jakarta.validation.constraints.NotBlank;
public record ExceptionCreateDTO(@NotBlank String receiveOrderId,@NotBlank String type,@NotBlank String reason) {}
