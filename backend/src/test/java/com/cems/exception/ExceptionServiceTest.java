package com.cems.exception;
import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.time.BusinessClock;
import com.cems.exception.dto.*;
import com.cems.exception.entity.ExceptionOrder;
import com.cems.exception.internal.ExceptionParticipant;
import com.cems.exception.mapper.*;
import com.cems.exception.service.impl.ExceptionServiceImpl;
import com.cems.receive.entity.ReceiveOrder;
import com.cems.receive.internal.*;
import com.cems.notification.internal.NotificationWriter;
import com.cems.statuslog.internal.StatusLogPort;
import com.cems.statuslog.mapper.StatusLogMapper;
import org.junit.jupiter.api.*;
import java.time.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ExceptionServiceTest {
    private final ExceptionOrderMapper orders=mock(ExceptionOrderMapper.class);
    private final ExceptionQueryMapper queries=mock(ExceptionQueryMapper.class);
    private final ReceiveRowAccess rows=mock(ReceiveRowAccess.class);
    private final ExceptionParticipant participant=new ExceptionParticipant(orders,mock(StatusLogPort.class));
    private final NotificationWriter notifications=mock(NotificationWriter.class);
    private final StatusLogPort logs=mock(StatusLogPort.class);
    private final BusinessClock clock=new BusinessClock(Clock.fixed(Instant.parse("2026-12-06T02:00:00Z"),ZoneOffset.UTC));
    private final ExceptionServiceImpl service=new ExceptionServiceImpl(orders,queries,rows,participant,notifications,logs,mock(StatusLogMapper.class),clock,new OverduePolicy(72));
    private final LocalDateTime now=clock.now();
    private ReceiveOrder parent;
    @BeforeEach void setup(){parent=new ReceiveOrder();parent.id=23L;parent.studentId=1L;parent.address="Old";parent.status="NOTIFIED";parent.firstNotifiedAt=now.minusHours(72);when(rows.lockById(23L)).thenReturn(parent);when(orders.lockActive(23L)).thenReturn(List.of());}
    @AfterEach void clear(){UserContext.clear();}
    private void staff(){UserContext.set(new CurrentUser(13,UserRole.STAFF));}
    private void admin(){UserContext.set(new CurrentUser(16,UserRole.ADMIN));}
    private ExceptionOrder active(long id,String type,String status){var e=new ExceptionOrder();e.id=id;e.receiveOrderId=23L;e.type=type;e.status=status;return e;}
    private void target(ExceptionOrder e,ExceptionOrder... others){when(queries.parentId(e.id)).thenReturn(23L);var list=new java.util.ArrayList<ExceptionOrder>();list.add(e);list.addAll(List.of(others));when(orders.lockActive(23L)).thenReturn(list);}
    @Test void rejectsBeforeOverdueThreshold(){staff();parent.firstNotifiedAt=now.minusHours(72).plusNanos(1);assertEquals(ErrorCode.NOT_OVERDUE,assertThrows(BusinessException.class,()->service.create(new ExceptionCreateDTO("23","OVERDUE","reason"))).error());verify(orders,never()).insert(any(ExceptionOrder.class));}
    @Test void rejectsSameActiveType(){staff();when(orders.lockActive(23L)).thenReturn(List.of(active(42,"ADDRESS_ERROR","OPEN")));assertEquals(ErrorCode.ACTIVE_EXCEPTION_EXISTS,assertThrows(BusinessException.class,()->service.create(new ExceptionCreateDTO("23","ADDRESS_ERROR","reason"))).error());}
    @Test void allowsDifferentTypeAtExactThreshold(){staff();when(orders.lockActive(23L)).thenReturn(List.of(active(42,"ADDRESS_ERROR","OPEN")));when(orders.insert(any(ExceptionOrder.class))).thenAnswer(i->{i.<ExceptionOrder>getArgument(0).id=43L;return 1;});when(orders.record(43L,"REGISTER",13L,now,"reason")).thenReturn(1);assertEquals("43",service.create(new ExceptionCreateDTO("23","OVERDUE","reason")).id());verify(logs).appendException(43L,null,ExceptionStatus.OPEN,ExceptionAction.REGISTER,13L,now,"异常登记");}
    @Test void blocksReminderIfAddressErrorActive(){staff();target(active(42,"OVERDUE","PROCESSING"),active(43,"ADDRESS_ERROR","OPEN"));assertEquals(ErrorCode.ADDRESS_ERROR_BLOCKED,assertThrows(BusinessException.class,()->service.remind(42,new ActionDTO())).error());verifyNoInteractions(notifications,logs);}
    @Test void reminderDoesNotChangeStatus(){staff();target(active(42,"OVERDUE","PROCESSING"));when(notifications.createNotification(23,1,NotificationKind.OVERDUE_REMINDER,13,now)).thenReturn(99L);when(queries.linkedRecord(42,"REMIND",13,now,"超期取件提醒",null,null,99L)).thenReturn(1);assertEquals("PROCESSING",service.remind(42,new ActionDTO()).status());verifyNoInteractions(logs);verify(orders,never()).start(anyLong());verify(orders,never()).resolve(anyLong(),anyLong(),any(),anyString());}
    @Test void rejectsSqlEquivalentAddress(){admin();target(active(42,"ADDRESS_ERROR","PROCESSING"));when(queries.addressDiffers("Old","OLD")).thenReturn(false);assertEquals(ErrorCode.INVALID_PARAMETER,assertThrows(BusinessException.class,()->service.resolveAddress(42,new AddressResolveDTO("OLD","fixed","note"))).error());verify(rows,never()).updateAddress(anyLong(),anyString());verifyNoInteractions(notifications,logs);}
    @Test void addressCorrectionNotifiesOnlyAfterFirstNotice(){admin();target(active(42,"ADDRESS_ERROR","PROCESSING"));when(queries.addressDiffers("Old","New")).thenReturn(true);when(orders.resolve(42,16,now,"fixed")).thenReturn(1);when(notifications.createNotification(23,1,NotificationKind.ADDRESS_UPDATED,16,now)).thenReturn(99L);when(queries.linkedRecord(42,"CORRECT_ADDRESS",16,now,"note","Old","New",99L)).thenReturn(1);assertEquals("RESOLVED",service.resolveAddress(42,new AddressResolveDTO("New","fixed","note")).status());verify(rows).updateAddress(23,"New");verify(logs).appendException(42,ExceptionStatus.PROCESSING,ExceptionStatus.RESOLVED,ExceptionAction.CORRECT_ADDRESS,16,now,"note");}
    @Test void studentCannotReadAnotherStudentsException(){UserContext.set(new CurrentUser(2,UserRole.STUDENT));when(queries.visible(42,2L)).thenReturn(null);assertEquals(ErrorCode.NOT_FOUND,assertThrows(BusinessException.class,()->service.detail(42)).error());}
    @Test void autoResolutionOfOpenOverdueUsesTwoTransitions(){var log=mock(StatusLogPort.class);var p=new ExceptionParticipant(orders,log);var e=active(42,"OVERDUE","OPEN");when(orders.start(42)).thenReturn(1);when(orders.resolve(42,13,now,"已完成取件，超期异常已结案")).thenReturn(1);when(orders.record(eq(42L),anyString(),eq(13L),eq(now),anyString())).thenReturn(1);p.resolveOverdueAfterPickup(List.of(e),13,now);var order=inOrder(log);order.verify(log).appendException(eq(42L),eq(ExceptionStatus.OPEN),eq(ExceptionStatus.PROCESSING),eq(ExceptionAction.AUTO_START),eq(13L),eq(now),anyString());order.verify(log).appendException(eq(42L),eq(ExceptionStatus.PROCESSING),eq(ExceptionStatus.RESOLVED),eq(ExceptionAction.AUTO_RESOLVE),eq(13L),eq(now),anyString());}
}
