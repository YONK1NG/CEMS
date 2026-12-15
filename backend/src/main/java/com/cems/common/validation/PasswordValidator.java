package com.cems.common.validation;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import java.nio.charset.StandardCharsets;

public final class PasswordValidator {
    private PasswordValidator() {}
    public static boolean isValid(String value) {
        return value != null && value.codePointCount(0, value.length()) >= 8
                && StandardCharsets.UTF_8.newEncoder().canEncode(value)
                && value.getBytes(StandardCharsets.UTF_8).length <= 72;
    }
    public static void requireValid(String value) {
        if (!isValid(value)) throw new BusinessException(ErrorCode.INVALID_PARAMETER);
    }
}
