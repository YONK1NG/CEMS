package com.cems.common.validation;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;

public record PageQuery(int page, int size) {
    public PageQuery {
        if (page < 1 || page > 1_000_000 || size < 1 || size > 100) throw invalid();
    }
    public static PageQuery parse(String page, String size) {
        return new PageQuery(number(page, 1), number(size, 10));
    }
    private static int number(String raw, int fallback) {
        if (raw == null) return fallback;
        if (!raw.strip().matches("[1-9][0-9]{0,6}")) throw invalid();
        return Integer.parseInt(raw.strip());
    }
    public <T> Page<T> toPage() { return new Page<>(page, size); }
    private static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_PARAMETER); }
}
