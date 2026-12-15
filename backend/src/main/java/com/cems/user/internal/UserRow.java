package com.cems.user.internal;
import java.time.LocalDateTime;
/** Internal projection; never expose this type in an HTTP response. */
public class UserRow {
    public Long id;
    public String username;
    public String displayName;
    public String role;
    public Boolean enabled;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public String passwordHash; // populated only by the login query
}
