package com.cems.user.vo;
import com.cems.common.enums.UserRole;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.IdCodec;
import com.cems.user.internal.UserRow;
public record UserVO(String id, String username, String displayName, UserRole role, boolean enabled,
                     String createdAt, String updatedAt) {
    public static UserVO from(UserRow row) {
        return new UserVO(IdCodec.formatId(row.id), row.username, row.displayName, UserRole.valueOf(row.role),
                Boolean.TRUE.equals(row.enabled), BusinessClock.toApiTime(row.createdAt), BusinessClock.toApiTime(row.updatedAt));
    }
}
