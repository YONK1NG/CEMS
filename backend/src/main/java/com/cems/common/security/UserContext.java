package com.cems.common.security;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import java.util.Arrays;
public final class UserContext {
    private static final ThreadLocal<CurrentUser> LOCAL = new ThreadLocal<>();
    private UserContext() {}
    public static void set(CurrentUser user) { LOCAL.set(java.util.Objects.requireNonNull(user)); }
    public static CurrentUser require() {
        CurrentUser user = LOCAL.get();
        if (user == null) throw new BusinessException(ErrorCode.INVALID_TOKEN);
        return user;
    }
    public static CurrentUser requireRole(UserRole... roles) {
        CurrentUser user = require();
        if (Arrays.stream(roles).noneMatch(role -> role == user.role()))
            throw new BusinessException(ErrorCode.FORBIDDEN);
        return user;
    }
    public static void clear() { LOCAL.remove(); }
}
