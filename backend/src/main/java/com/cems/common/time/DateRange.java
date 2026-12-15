package com.cems.common.time;

import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/** Half-open interval [from, to), in the business timezone. */
public record DateRange(LocalDateTime from, LocalDateTime to) {
    public DateRange {
        if (from == null || to == null || !from.isBefore(to)) throw invalid();
    }
    public static Optional<DateRange> optional(String from, String to) {
        if (from == null && to == null) return Optional.empty();
        return Optional.of(required(from, to));
    }
    public static DateRange required(String from, String to) {
        return new DateRange(parse(from).atStartOfDay(), parse(to).atStartOfDay());
    }
    private static LocalDate parse(String raw) {
        if (raw == null || !raw.strip().matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) throw invalid();
        try {
            LocalDate date = LocalDate.parse(raw.strip());
            if (date.getYear() < 1) throw invalid();
            return date;
        } catch (DateTimeParseException ex) { throw invalid(); }
    }
    private static BusinessException invalid() { return new BusinessException(ErrorCode.INVALID_PARAMETER); }
}
