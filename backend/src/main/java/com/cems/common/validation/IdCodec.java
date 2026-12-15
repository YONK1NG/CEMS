package com.cems.common.validation;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;

public final class IdCodec {
    private IdCodec() {}
    public static long parseId(String raw) {
        if (raw == null || !raw.strip().matches("[1-9][0-9]{0,18}")) throw invalid();
        try { return Long.parseLong(raw.strip()); }
        catch (NumberFormatException ex) { throw invalid(); }
    }
    public static String formatId(long id) {
        if (id <= 0) throw new IllegalArgumentException("Nonpositive database identifier");
        return Long.toString(id);
    }
    private static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_PARAMETER); }
}
