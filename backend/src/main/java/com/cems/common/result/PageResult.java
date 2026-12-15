package com.cems.common.result;

import com.baomidou.mybatisplus.core.metadata.IPage;
import java.util.List;

public record PageResult<T>(List<T> records, long total, int page, int size) {
    public PageResult {
        records = List.copyOf(records);
        if (total < 0 || page < 1 || page > 1_000_000 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Invalid page result");
        }
    }
    public static <T> PageResult<T> from(IPage<T> source) {
        return new PageResult<>(source.getRecords(), source.getTotal(),
                Math.toIntExact(source.getCurrent()), Math.toIntExact(source.getSize()));
    }
}
