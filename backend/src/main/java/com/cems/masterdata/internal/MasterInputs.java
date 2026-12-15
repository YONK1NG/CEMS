package com.cems.masterdata.internal;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import java.nio.charset.StandardCharsets;
public final class MasterInputs {
    private MasterInputs() {}
    public static String code(String raw) {
        if (raw == null || !raw.strip().matches("[A-Z0-9_-]{1,32}")) throw new BusinessException(ErrorCode.INVALID_PARAMETER);
        return raw.strip();
    }
    public static String name(String raw) {
        if (raw == null) throw new BusinessException(ErrorCode.INVALID_PARAMETER);
        String value = raw.strip();
        if (value.isEmpty() || value.codePointCount(0,value.length()) > 64 || !StandardCharsets.UTF_8.newEncoder().canEncode(value))
            throw new BusinessException(ErrorCode.INVALID_PARAMETER);
        return value;
    }
    public static Boolean effectiveEnabled(UserRole role, Boolean requested) {
        if (role == UserRole.ADMIN) return requested;
        if (requested != null) throw new BusinessException(ErrorCode.FORBIDDEN);
        return Boolean.TRUE;
    }
}
