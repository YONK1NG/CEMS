package com.cems.common.validation;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
public final class BusinessInputs {
    private BusinessInputs() {}
    public static String text(String raw, int max) {
        if (raw == null || raw.strip().isEmpty() || raw.strip().codePointCount(0,raw.strip().length()) > max || !java.nio.charset.StandardCharsets.UTF_8.newEncoder().canEncode(raw)) throw invalid();
        return raw.strip();
    }
    public static String tracking(String raw) {
        String v = text(raw,64); if (!v.matches("[A-Za-z0-9_-]{1,64}")) throw invalid(); return v;
    }
    public static String pickupCode(String raw) {
        String v = text(raw,6); if (!v.matches("[0-9]{6}")) throw invalid(); return v;
    }
    public static String remark(String raw,String fallback) { return raw == null ? fallback : text(raw,500); }
    public static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_PARAMETER); }
    public static void changed(int count) { if (count != 1) throw new IllegalStateException("Unexpected affected row count"); }
}
