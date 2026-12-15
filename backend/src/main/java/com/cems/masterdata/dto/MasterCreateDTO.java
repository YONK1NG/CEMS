package com.cems.masterdata.dto;
import jakarta.validation.constraints.NotNull;
public record MasterCreateDTO(@NotNull String code, @NotNull String name) {}
