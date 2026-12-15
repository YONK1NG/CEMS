package com.cems.receive;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.*;
import com.cems.common.time.BusinessClock;
import com.cems.receive.dto.*;
import com.cems.receive.internal.*;
import com.cems.receive.mapper.ReceiveMapper;
import com.cems.receive.entity.ReceiveOrder;
import com.cems.receive.service.impl.ReceiveServiceImpl;
import com.cems.receive.vo.ReceiveActionVO;
import com.cems.exception.mapper.ExceptionOrderMapper;
import com.cems.statuslog.mapper.StatusLogMapper;
import org.junit.jupiter.api.*;
import org.springframework.dao.DuplicateKeyException;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class ReceiveServiceTest {
    private final ReceiveMapper mapper=mock(ReceiveMapper.class);
    private final ReceiveTransactions tx=mock(ReceiveTransactions.class);
    private final ReceiveServiceImpl service=new ReceiveServiceImpl(mapper,mock(ExceptionOrderMapper.class),mock(StatusLogMapper.class),tx,new BusinessClock(Clock.systemUTC()),new OverduePolicy(72));
    @AfterEach void clear(){UserContext.clear();}
    @Test void codeCollisionRetriesEntireWorker(){
        UserContext.set(new CurrentUser(13,UserRole.STAFF));var dto=new ReceiveCreateDTO("1","T1","1","A","1");var result=new ReceiveActionVO("23","IN_STOCK","time");
        when(tx.create(dto)).thenThrow(new DuplicateKeyException("uq_receive_order_pickup_code")).thenReturn(result);
        assertEquals(result,service.create(dto));verify(tx,times(2)).create(dto);
    }
    @Test void trackingDuplicateDoesNotRetry(){
        UserContext.set(new CurrentUser(13,UserRole.STAFF));var dto=new ReceiveCreateDTO("1","T1","1","A","1");
        when(tx.create(dto)).thenThrow(new DuplicateKeyException("uq_receive_order_company_id_tracking_no"));
        assertEquals(ErrorCode.DUPLICATE_IDENTIFIER,assertThrows(BusinessException.class,()->service.create(dto)).error());verify(tx).create(dto);
    }
    @Test void collisionLimit(){
        UserContext.set(new CurrentUser(13,UserRole.STAFF));var dto=new ReceiveCreateDTO("1","T1","1","A","1");
        when(tx.create(dto)).thenThrow(new DuplicateKeyException("uq_receive_order_pickup_code"));
        assertEquals(ErrorCode.PICKUP_CODE_COLLISION,assertThrows(BusinessException.class,()->service.create(dto)).error());verify(tx,times(10)).create(dto);
    }
    @Test void cannotSeeAnotherStudentCode(){
        UserContext.set(new CurrentUser(2,UserRole.STUDENT));var r=new ReceiveOrder();r.studentId=1L;r.status="NOTIFIED";r.pickupCode="000123";when(mapper.selectById(23L)).thenReturn(r);
        assertEquals(ErrorCode.NOT_FOUND,assertThrows(BusinessException.class,()->service.pickupCode(23L)).error());
    }
    @Test void wrongCodeMapsAfterWorkerReturns(){
        UserContext.set(new CurrentUser(13,UserRole.STAFF));var dto=new PickupDTO();dto.setPickupCode("000123");
        when(tx.pickup(23L,dto)).thenReturn(new ReceiveTransactions.PickupOutcome(null,BusinessException.pickupWrong(4)));
        assertEquals(ErrorCode.PICKUP_CODE_WRONG,assertThrows(BusinessException.class,()->service.pickup(23L,dto)).error());
    }
    @Test void overdueExactBoundary(){var policy=new OverduePolicy(72);var now=LocalDateTime.of(2026,12,6,10,0);var cutoff=policy.cutoff(now);assertTrue(policy.overdue("NOTIFIED",cutoff,cutoff));assertFalse(policy.overdue("NOTIFIED",cutoff.plusNanos(1),cutoff));assertFalse(policy.overdue("PICKED_UP",cutoff,cutoff));}
}
