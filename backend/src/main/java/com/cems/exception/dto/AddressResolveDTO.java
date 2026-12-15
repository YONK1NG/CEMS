package com.cems.exception.dto;
import jakarta.validation.constraints.NotBlank;
public record AddressResolveDTO(@NotBlank String newAddress,@NotBlank String resultSummary,@NotBlank String remark) {}
