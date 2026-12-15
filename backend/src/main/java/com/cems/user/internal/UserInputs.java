package com.cems.user.internal;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
public final class UserInputs {
    private UserInputs() {}
    public static String username(String raw) {
        if (raw == null || !raw.strip().matches("[a-z0-9_]{3,40}")) throw new BusinessException(ErrorCode.INVALID_PARAMETER);
        return raw.strip();
    }
    public static String displayName(String raw) {
        if (raw == null || raw.strip().isEmpty() || raw.strip().codePointCount(0,raw.strip().length()) > 64
                || !java.nio.charset.StandardCharsets.UTF_8.newEncoder().canEncode(raw))
            throw new BusinessException(ErrorCode.INVALID_PARAMETER);
        return raw.strip();
    }
}
