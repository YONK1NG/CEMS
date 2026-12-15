package com.cems.statistics;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.time.BusinessClock;
import com.cems.receive.internal.OverduePolicy;
import com.cems.statistics.internal.*;
import com.cems.statistics.mapper.StatisticsMapper;
import com.cems.statistics.service.impl.StatisticsServiceImpl;
import java.time.*;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class StatisticsServiceTest {
    private final StatisticsMapper mapper=mock(StatisticsMapper.class);
    private final BusinessClock clock=new BusinessClock(Clock.fixed(Instant.parse("2026-12-06T02:00:00Z"),ZoneOffset.UTC));
    private final StatisticsServiceImpl service=new StatisticsServiceImpl(mapper,clock,new OverduePolicy(48));
    private final LocalDateTime from=LocalDate.parse("2026-12-01").atStartOfDay(),to=LocalDate.parse("2026-12-07").atStartOfDay();
    @AfterEach void clear(){UserContext.clear();}
    private void staff(){UserContext.set(new CurrentUser(13,UserRole.STAFF));}
    @Test void overviewUsesSameCutoffAndHalfOpenRange(){
        staff();when(mapper.overdue(clock.now().minusHours(48))).thenReturn(6L);when(mapper.pendingSignature()).thenReturn(2L);
        when(mapper.receiveCount(from,to)).thenReturn(22L);when(mapper.sendCount(from,to)).thenReturn(15L);
        when(mapper.dispatchedCount(from,to)).thenReturn(5L);when(mapper.signedCount(from,to)).thenReturn(10L);
        var v=service.overview("2026-12-01","2026-12-07");
        assertEquals("2026-12-06T10:00:00.000+08:00",v.asOf());assertEquals(48,v.overdueThresholdHours());
        assertEquals(6L,v.overdueCount());assertEquals(2L,v.pendingSignatureCount());assertEquals(22L,v.receiveCount());
        assertEquals(15L,v.sendApplicationCount());assertEquals(5L,v.dispatchedCount());assertEquals(10L,v.signedOrArchivedCount());assertEquals("45.45",v.signatureRate());
        verify(mapper).overdue(clock.now().minusHours(48));verify(mapper).dispatchedCount(from,to);
    }
    @Test void emptyRangeStillContainsGlobalCounts(){staff();when(mapper.overdue(any())).thenReturn(7L);when(mapper.pendingSignature()).thenReturn(3L);var v=service.overview("2026-12-01","2026-12-07");assertEquals("0.00",v.signatureRate());assertEquals(7L,v.overdueCount());assertEquals(3L,v.pendingSignatureCount());}
    @Test void distributionFillsZerosInEnumOrder(){staff();var row=new StatusCountRow();row.status="ARCHIVED";row.count=9;when(mapper.receiveDistribution(from,to)).thenReturn(List.of(row));when(mapper.sendDistribution(from,to)).thenReturn(List.of());var v=service.distribution("2026-12-01","2026-12-07");assertEquals(List.of("IN_STOCK","NOTIFIED","PICKED_UP","SIGNED","ARCHIVED"),v.receive().stream().map(r->r.status()).toList());assertEquals(0L,v.receive().getFirst().count());assertEquals(9L,v.receive().getLast().count());assertEquals(7,v.send().size());assertEquals(0L,v.send().stream().mapToLong(r->r.count()).sum());}
    @Test void invalidRangeNeverQueries(){staff();for(String[] pair:new String[][]{{null,"2026-12-07"},{"2026-12-07","2026-12-07"},{"2026-02-30","2026-12-07"}}){assertEquals(ErrorCode.INVALID_PARAMETER,assertThrows(BusinessException.class,()->service.overview(pair[0],pair[1])).error());}verifyNoInteractions(mapper);}
    @Test void studentDenied(){UserContext.set(new CurrentUser(1,UserRole.STUDENT));assertEquals(ErrorCode.FORBIDDEN,assertThrows(BusinessException.class,()->service.distribution("2026-12-01","2026-12-07")).error());verifyNoInteractions(mapper);}
    @Test void ratePrecision(){assertEquals("0.00",StatisticsPolicy.signatureRate(0,0));assertEquals("66.67",StatisticsPolicy.signatureRate(2,3));assertEquals("100.00",StatisticsPolicy.signatureRate(Long.MAX_VALUE,Long.MAX_VALUE));assertThrows(IllegalArgumentException.class,()->StatisticsPolicy.signatureRate(2,1));}
}
