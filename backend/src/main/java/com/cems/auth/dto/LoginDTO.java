package com.cems.auth.dto;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;
public record LoginDTO(@NotNull String username, @NotNull @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password) {
    @Override public String toString() { return "LoginDTO[redacted]"; }
}
