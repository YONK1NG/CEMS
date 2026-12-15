package com.cems.common;

import com.cems.common.exception.BusinessException;
import com.cems.common.time.BusinessClock;
import com.cems.common.time.DateRange;
import com.cems.common.validation.*;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import static org.junit.jupiter.api.Assertions.*;

class CommonValidationTest {
    @Test void ids() {
        assertEquals(Long.MAX_VALUE, IdCodec.parseId("9223372036854775807"));
        for (String bad : new String[]{"0", "-1", "01", "1.0", "9223372036854775808", ""}) {
            assertThrows(BusinessException.class, () -> IdCodec.parseId(bad));
        }
    }
    @Test void decimals() {
        assertEquals(new BigDecimal("1.250"), DecimalValidator.parseWeight("1.250"));
        assertEquals(new BigDecimal("0.00"), DecimalValidator.parseFee("0.00"));
        assertThrows(BusinessException.class, () -> DecimalValidator.parseWeight("0.000"));
        assertThrows(BusinessException.class, () -> DecimalValidator.parseWeight("1.2"));
        assertThrows(BusinessException.class, () -> DecimalValidator.parseFee("100000000.00"));
    }
    @Test void pages() {
        assertEquals(new PageQuery(1, 10), PageQuery.parse(null, null));
        assertEquals(new PageQuery(1000000, 100), PageQuery.parse("1000000", "100"));
        assertThrows(BusinessException.class, () -> PageQuery.parse("0", "10"));
        assertThrows(BusinessException.class, () -> PageQuery.parse("1", "101"));
    }
    @Test void dateRangesAndClock() {
        assertTrue(DateRange.optional(null, null).isEmpty());
        assertThrows(BusinessException.class, () -> DateRange.optional("2026-12-01", null));
        assertThrows(BusinessException.class, () -> DateRange.required("2026-02-30", "2026-03-01"));
        assertThrows(BusinessException.class, () -> DateRange.required("2026-12-01", "2026-12-01"));
        assertEquals("2026-12-02T00:00", DateRange.required("2026-12-01", "2026-12-02").to().toString());
        BusinessClock clock = new BusinessClock(Clock.fixed(Instant.parse("2026-12-06T00:00:00.123456Z"), ZoneOffset.UTC));
        assertEquals("2026-12-06T08:00:00.123+08:00", BusinessClock.toApiTime(clock.now()));
    }
    @Test void passwordBytes() {
        assertFalse(PasswordValidator.isValid("1234567"));
        assertTrue(PasswordValidator.isValid("12345678"));
        assertTrue(PasswordValidator.isValid("中".repeat(24)));
        assertFalse(PasswordValidator.isValid("中".repeat(25)));
    }
    @Test void queryParameters() {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addParameter("page", "1");
        QueryParams.validate(request, "page");
        assertThrows(BusinessException.class, () -> QueryParams.validate(request));
        request.addParameter("page", "2");
        assertThrows(BusinessException.class, () -> QueryParams.validate(request, "page"));
        assertThrows(BusinessException.class, () -> QueryParams.parseBoolean("1"));
    }
}
