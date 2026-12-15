package com.cems.statistics.internal;
import com.cems.statistics.vo.StatusCountVO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
public final class StatisticsPolicy {
    private StatisticsPolicy() {}
    public static String signatureRate(long signed, long total) {
        if (signed < 0 || total < 0 || signed > total) throw new IllegalArgumentException("Invalid statistics counts");
        if (total == 0) return "0.00";
        return BigDecimal.valueOf(signed).multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP).toPlainString();
    }
    public static <E extends Enum<E>> List<StatusCountVO> complete(E[] states, List<StatusCountRow> rows) {
        Map<String, Long> counts = new HashMap<>();
        for (var row : rows) {
            if (row.count < 0 || counts.putIfAbsent(row.status, row.count) != null)
                throw new IllegalStateException("Invalid grouped count");
        }
        List<StatusCountVO> result = new ArrayList<>();
        for (E state : states) {
            Long count = counts.remove(state.name());
            result.add(new StatusCountVO(state.name(), count == null ? 0L : count));
        }
        if (!counts.isEmpty()) throw new IllegalStateException("Unexpected status in database");
        return List.copyOf(result);
    }
}
