package com.cems.send;
import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.PageQuery;
import com.cems.masterdata.internal.*;
import com.cems.user.internal.*;
import com.cems.statuslog.internal.StatusLogPort;
import com.cems.statuslog.mapper.StatusLogMapper;
import com.cems.send.dto.*;
import com.cems.send.entity.SendOrder;
import com.cems.send.mapper.SendMapper;
import com.cems.send.service.impl.SendServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.dao.DuplicateKeyException;
import java.math.BigDecimal;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class SendServiceTest {
    private final SendMapper mapper=mock(SendMapper.class);
    private final StudentAccess students=mock(StudentAccess.class);
    private final CompanyAccess companies=mock(CompanyAccess.class);
    private final StatusLogPort logs=mock(StatusLogPort.class);
    private final StatusLogMapper logMapper=mock(StatusLogMapper.class);
    private final BusinessClock clock=new BusinessClock(Clock.fixed(Instant.parse("2026-12-06T02:00:00Z"),ZoneOffset.UTC));
    private final LocalDateTime now=clock.now();
    private final SendServiceImpl service=new SendServiceImpl(mapper,students,companies,logs,logMapper,clock);
    @AfterEach void clear(){UserContext.clear();}
    private void staff(){UserContext.set(new CurrentUser(13,UserRole.STAFF));}
    private void student(long id){UserContext.set(new CurrentUser(id,UserRole.STUDENT));}
    private SendOrder row(String status){var r=new SendOrder();r.id=20L;r.studentId=1L;r.companyId=1L;r.status=status;r.companyName="snapshot";r.createdAt=now;when(mapper.lockById(20L)).thenReturn(r);when(mapper.selectById(20L)).thenReturn(r);return r;}
    private SendCreateDTO createDto(){return new SendCreateDTO("1","Sender","00000","A","Recipient","00001","B","Books");}
    private SendVerifyDTO verifyDto(){var d=new SendVerifyDTO();d.setWeightKg("1.250");d.setFee("8.50");return d;}
    private SendCollectDTO collectDto(){var d=new SendCollectDTO();d.setTrackingNo("STEP07-TEST");return d;}
    @Test void creationLocksReferencesAndWritesBothRecords(){
        student(1);when(students.lockEnabledStudent(1)).thenReturn(new StudentRef(1,"student"));when(companies.lockEnabledCompany(1)).thenReturn(new CompanyRef(1,"CO","snapshot"));
        when(mapper.insert(any(SendOrder.class))).thenAnswer(i->{SendOrder r=i.getArgument(0);assertEquals("snapshot",r.companyName);assertNull(r.trackingNo);assertNull(r.weightKg);assertNull(r.fee);r.id=20L;return 1;});
        when(mapper.record(20,"SUBMIT",1,now,"学生提交寄件申请",null,null)).thenReturn(1);
        assertEquals("PENDING",service.create(createDto()).status());var order=inOrder(students,companies,mapper,logs);order.verify(students).lockEnabledStudent(1);order.verify(companies).lockEnabledCompany(1);order.verify(mapper).insert(any(SendOrder.class));order.verify(mapper).record(20,"SUBMIT",1,now,"学生提交寄件申请",null,null);order.verify(logs).appendSend(20,null,SendStatus.PENDING,SendAction.SUBMIT,1,now,"学生提交寄件申请");
    }
    @Test void verifyUpdatesDecimalThenRecords(){staff();row("ACCEPTED");when(mapper.verifyOrder(20,new BigDecimal("1.250"),new BigDecimal("8.50"))).thenReturn(1);when(mapper.record(20,"VERIFY",13,now,"重量及费用核验",null,null)).thenReturn(1);assertEquals("VERIFIED",service.verifyOrder(20,verifyDto()).status());verify(logs).appendSend(20,SendStatus.ACCEPTED,SendStatus.VERIFIED,SendAction.VERIFY,13,now,"重量及费用核验");}
    @Test void duplicateTrackingDoesNotAppendRecords(){staff();row("VERIFIED");when(mapper.collect(20,"STEP07-TEST")).thenThrow(new DuplicateKeyException("uq_send_order_company_id_tracking_no"));assertEquals(ErrorCode.DUPLICATE_IDENTIFIER,assertThrows(BusinessException.class,()->service.collect(20,collectDto())).error());verifyNoInteractions(logs);verify(mapper,never()).record(anyLong(),anyString(),anyLong(),any(),anyString(),any(),any());}
    @Test void cancelOtherStudentsOrder(){student(2);row("PENDING");assertEquals(ErrorCode.NOT_FOUND,assertThrows(BusinessException.class,()->service.cancel(20,new ReasonDTO("cancel"))).error());verify(mapper,never()).transition(anyLong(),anyString(),anyString());}
    @Test void cannotSkipState(){staff();row("PENDING");assertEquals(ErrorCode.INVALID_STATE,assertThrows(BusinessException.class,()->service.dispatch(20,new ActionDTO())).error());verify(mapper,never()).dispatch(anyLong(),any());verifyNoInteractions(logs);}
    @Test void verifiedRejectMustReturnParcel(){staff();row("VERIFIED");assertEquals(ErrorCode.INVALID_PARAMETER,assertThrows(BusinessException.class,()->service.reject(20,new SendRejectDTO("reason",false,false))).error());verify(mapper,never()).transition(anyLong(),anyString(),anyString());}
    @Test void validRejectionRecordsReturnFlags(){staff();row("VERIFIED");when(mapper.transition(20,"VERIFIED","REJECTED")).thenReturn(1);when(mapper.record(20,"REJECT",13,now,"reason",true,true)).thenReturn(1);assertEquals("REJECTED",service.reject(20,new SendRejectDTO("reason",true,true)).status());verify(logs).appendSend(20,SendStatus.VERIFIED,SendStatus.REJECTED,SendAction.REJECT,13,now,"reason");}
    @Test void recordFailureStopsLogAppend(){staff();row("PENDING");when(mapper.transition(20,"PENDING","ACCEPTED")).thenReturn(1);assertThrows(IllegalStateException.class,()->service.accept(20,new ActionDTO()));verifyNoInteractions(logs);}
    @Test void studentCannotUseInternalRecordsOrStudentFilter(){student(1);assertEquals(ErrorCode.FORBIDDEN,assertThrows(BusinessException.class,()->service.records(20,new PageQuery(1,10))).error());assertEquals(ErrorCode.FORBIDDEN,assertThrows(BusinessException.class,()->service.list(new PageQuery(1,10),null,null,"1",null,null,null)).error());verifyNoInteractions(mapper);}
}
