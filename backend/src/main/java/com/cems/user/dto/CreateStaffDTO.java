package com.cems.user.dto;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonProperty;
public record CreateStaffDTO(@NotNull String username, @NotNull @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) String password, @NotNull String displayName) {
    @Override public String toString() { return "CreateStaffDTO[redacted]"; }
}
