package com.cems.common.validation;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import java.util.Set;

/** Every controller must call this with its own allowed query names. */
public final class QueryParams {
    private QueryParams() {}
    public static void validate(HttpServletRequest request, String... allowedNames) {
        Set<String> allowed = Set.of(allowedNames);
        request.getParameterMap().forEach((key, values) -> {
            if (!allowed.contains(key) || values == null || values.length != 1
                    || values[0] == null || values[0].isBlank()) throw invalid();
        });
    }
    public static String optionalText(String value) {
        if (value == null) return null;
        String text = value.strip();
        if (text.isEmpty()) throw invalid();
        return text;
    }
    public static boolean parseBoolean(String value) {
        String text = optionalText(value);
        if ("true".equals(text)) return true;
        if ("false".equals(text)) return false;
        throw invalid();
    }
    public static <E extends Enum<E>> E parseEnum(String value, Class<E> type) {
        String text = optionalText(value);
        if (text == null) throw invalid();
        try { return Enum.valueOf(type, text); }
        catch (IllegalArgumentException ex) { throw invalid(); }
    }
    private static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_PARAMETER); }
}
