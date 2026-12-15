package com.cems.masterdata;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.PageQuery;
import com.cems.masterdata.dto.*;
import com.cems.masterdata.entity.ExpressCompany;
import com.cems.masterdata.internal.CompanyAccessImpl;
import com.cems.masterdata.mapper.CompanyMapper;
import com.cems.masterdata.service.impl.CompanyServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.dao.DuplicateKeyException;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
class CompanyServiceTest {
    private CompanyMapper mapper;
    private CompanyServiceImpl service;
    private ExpressCompany row;
    private final LocalDateTime before = LocalDateTime.of(2026, 11, 20, 9, 0);
    @BeforeEach void setup() {
        mapper = mock(CompanyMapper.class);
        service = new CompanyServiceImpl(mapper, new BusinessClock(Clock.fixed(Instant.parse("2026-11-20T02:00:00Z"), ZoneOffset.UTC)));
        row = new ExpressCompany(); row.id = 1L; row.code = "TEST1"; row.name = "Original"; row.enabled = true; row.createdAt = row.updatedAt = before;
        UserContext.set(new CurrentUser(16L, UserRole.ADMIN));
    }
    @AfterEach void cleanup() { UserContext.clear(); }
    @Test void staffListEnforcesEnabledAndRejectsExplicitFilter() {
        UserContext.set(new CurrentUser(13L, UserRole.STAFF));
        Page<ExpressCompany> result = new Page<>(1,10); result.setTotal(1); result.setRecords(List.of(row));
        when(mapper.listMasters(any(), isNull(), eq(true))).thenReturn(result);
        assertEquals("1", service.list(new PageQuery(1,10), null, null).records().getFirst().id());
        assertEquals(ErrorCode.FORBIDDEN, assertThrows(BusinessException.class, () -> service.list(new PageQuery(1,10), null, false)).error());
        verify(mapper).listMasters(any(), isNull(), eq(true));
    }
    @Test void createNormalizesAndMapsDuplicate() {
        when(mapper.insert(any(ExpressCompany.class))).thenAnswer(invocation -> { ExpressCompany r = invocation.getArgument(0); r.id = 2L; return 1; });
        var created = service.create(new MasterCreateDTO(" NEW_1 ", " New name "));
        assertEquals("NEW_1", created.code()); assertEquals("New name", created.name()); assertTrue(created.enabled());
        doThrow(new DuplicateKeyException("duplicate")).when(mapper).insert(any(ExpressCompany.class));
        assertEquals(ErrorCode.DUPLICATE_IDENTIFIER, assertThrows(BusinessException.class, () -> service.create(new MasterCreateDTO("NEW_1", "Other"))).error());
    }
    @Test void renameAndEnableAreIdempotent() {
        when(mapper.lockById(1L)).thenReturn(row);
        assertEquals("2026-11-20T09:00:00.000+08:00", service.rename(1L,new MasterUpdateDTO(" Original ")).updatedAt());
        service.setEnabled(1L,true);
        verify(mapper,never()).rename(anyLong(),anyString(),any());
        verify(mapper,never()).setEnabled(anyLong(),anyBoolean(),any());
        when(mapper.rename(eq(1L),eq("Changed"),any())).thenReturn(1);
        assertEquals("Changed",service.rename(1L,new MasterUpdateDTO("Changed")).name());
        when(mapper.setEnabled(eq(1L),eq(false),any())).thenReturn(1);
        assertFalse(service.setEnabled(1L,false).enabled());
        assertEquals("TEST1",row.code);
    }
    @Test void disabledReferenceAndMissingRowRejected() {
        CompanyAccessImpl access = new CompanyAccessImpl(mapper);
        when(mapper.lockById(1L)).thenReturn(row);
        assertEquals("TEST1",access.lockEnabledCompany(1L).code());
        row.enabled = false;
        assertEquals(ErrorCode.REFERENCE_DISABLED, assertThrows(BusinessException.class, () -> access.lockEnabledCompany(1L)).error());
        assertEquals(ErrorCode.NOT_FOUND, assertThrows(BusinessException.class, () -> service.rename(2L,new MasterUpdateDTO("New"))).error());
    }
    @Test void nonAdminCannotWrite() {
        UserContext.set(new CurrentUser(13L,UserRole.STAFF));
        assertEquals(ErrorCode.FORBIDDEN, assertThrows(BusinessException.class, () -> service.create(new MasterCreateDTO("X","X"))).error());
        verifyNoInteractions(mapper);
    }
}
