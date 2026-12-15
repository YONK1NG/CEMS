package com.cems.common.security;
import com.cems.common.enums.UserRole;
import java.lang.annotation.*;
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireRole { UserRole[] value(); }
