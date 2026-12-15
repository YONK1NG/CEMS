package com.cems.common.validation;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import java.math.BigDecimal;

public final class DecimalValidator {
    private DecimalValidator() {}
    public static BigDecimal parseWeight(String value) {
        BigDecimal n = parse(value, "(?:0|[1-9][0-9]{0,6})\\.[0-9]{3}");
        if (n.signum() <= 0) throw invalid();
        return n;
    }
    public static BigDecimal parseFee(String value) {
        return parse(value, "(?:0|[1-9][0-9]{0,7})\\.[0-9]{2}");
    }
    private static BigDecimal parse(String raw, String regex) {
        if (raw == null || !raw.strip().matches(regex)) throw invalid();
        return new BigDecimal(raw.strip());
    }
    private static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_PARAMETER); }
}
