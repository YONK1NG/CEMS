package com.cems.statuslog;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.validation.PageQuery;
import com.cems.statuslog.internal.AuditLogRow;
import com.cems.statuslog.mapper.AuditQueryMapper;
import com.cems.statuslog.service.impl.AuditServiceImpl;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AuditServiceTest {
    private final AuditQueryMapper mapper=mock(AuditQueryMapper.class);
    private final AuditServiceImpl service=new AuditServiceImpl(mapper);
    @AfterEach void clear(){UserContext.clear();}
    private void admin(){UserContext.set(new CurrentUser(16,UserRole.ADMIN));}
    private Page<AuditLogRow> page(){var r=new AuditLogRow();r.id=9007199254740993L;r.businessId=1;r.actorId=13;r.toStatus="IN_STOCK";r.action="CREATE";r.occurredAt=LocalDateTime.parse("2026-12-06T10:00:00");r.remark="audit";var p=new Page<AuditLogRow>(1,1,5);p.setRecords(List.of(r));return p;}
    @Test void receiveMapsIdsAndNullInitialStatus(){admin();when(mapper.receiveExists(1)).thenReturn(1L);when(mapper.receiveLogs(any(),eq(1L))).thenReturn(page());var v=service.list(BusinessType.RECEIVE,1,new PageQuery(1,1));assertEquals(5L,v.total());assertEquals(1,v.size());var r=v.records().getFirst();assertEquals("9007199254740993",r.id());assertEquals("1",r.businessId());assertEquals("13",r.actorId());assertNull(r.fromStatus());assertEquals("RECEIVE",r.businessType());assertEquals("2026-12-06T10:00:00.000+08:00",r.occurredAt());verify(mapper).receiveExists(1);verify(mapper).receiveLogs(any(),eq(1L));verifyNoMoreInteractions(mapper);}
    @Test void routesSendAndExceptionToFixedBranches(){admin();when(mapper.sendExists(1)).thenReturn(1L);when(mapper.exceptionExists(1)).thenReturn(1L);when(mapper.sendLogs(any(),eq(1L))).thenReturn(page());when(mapper.exceptionLogs(any(),eq(1L))).thenReturn(page());assertEquals("SEND",service.list(BusinessType.SEND,1,new PageQuery(1,1)).records().getFirst().businessType());assertEquals("EXCEPTION",service.list(BusinessType.EXCEPTION,1,new PageQuery(1,1)).records().getFirst().businessType());verify(mapper,never()).receiveExists(anyLong());}
    @Test void missingParentReturnsNotFoundWithoutReadingLogs(){admin();assertEquals(ErrorCode.NOT_FOUND,assertThrows(BusinessException.class,()->service.list(BusinessType.SEND,1,new PageQuery(1,10))).error());verify(mapper).sendExists(1);verifyNoMoreInteractions(mapper);}
    @Test void studentDenied(){UserContext.set(new CurrentUser(1,UserRole.STUDENT));assertEquals(ErrorCode.FORBIDDEN,assertThrows(BusinessException.class,()->service.list(BusinessType.RECEIVE,1,new PageQuery(1,10))).error());verifyNoInteractions(mapper);}
}
