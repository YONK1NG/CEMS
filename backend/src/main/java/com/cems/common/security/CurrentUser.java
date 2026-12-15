package com.cems.common.security;
import com.cems.common.enums.UserRole;
public record CurrentUser(long id, UserRole role) {}
