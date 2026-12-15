package com.cems.receive.service.impl;

import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.*;
import com.cems.common.time.*;
import com.cems.common.validation.*;
import com.cems.receive.dto.*;
import com.cems.receive.entity.ReceiveOrder;
import com.cems.receive.internal.*;
import com.cems.receive.mapper.ReceiveMapper;
import com.cems.receive.service.ReceiveService;
import com.cems.receive.vo.*;
import com.cems.exception.mapper.ExceptionOrderMapper;
import com.cems.statuslog.mapper.StatusLogMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import java.time.LocalDateTime;
import java.util.List;
@Service
public class ReceiveServiceImpl implements ReceiveService {
    private final ReceiveMapper mapper;private final ExceptionOrderMapper exceptions;private final StatusLogMapper logs;private final ReceiveTransactions tx;private final BusinessClock clock;private final OverduePolicy overdue;
    public ReceiveServiceImpl(ReceiveMapper mapper,ExceptionOrderMapper exceptions,StatusLogMapper logs,ReceiveTransactions tx,BusinessClock clock,OverduePolicy overdue){this.mapper=mapper;this.exceptions=exceptions;this.logs=logs;this.tx=tx;this.clock=clock;this.overdue=overdue;}
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public PageResult<ReceiveSummaryVO> list(PageQuery page,String status,String companyId,String studentId,String trackingNo,String late,String from,String to){
        var u=all();if(u.role()==UserRole.STUDENT&&studentId!=null)throw new BusinessException(ErrorCode.FORBIDDEN);
        Long student=u.role()==UserRole.STUDENT?Long.valueOf(u.id()):(studentId==null?null:Long.valueOf(IdCodec.parseId(studentId)));
        var range=DateRange.optional(from,to).orElse(null);var cutoff=overdue.cutoff(clock.now());
        var filter=new ReceiveFilter(student,companyId==null?null:IdCodec.parseId(companyId),status==null?null:QueryParams.parseEnum(status,ReceiveStatus.class).name(),trackingNo==null?null:BusinessInputs.tracking(trackingNo),late==null?null:QueryParams.parseBoolean(late),cutoff,range==null?null:range.from(),range==null?null:range.to());
        var p=mapper.list(page.<ReceiveOrder>toPage(),filter);return new PageResult<>(p.getRecords().stream().map(r->summary(r,cutoff)).toList(),p.getTotal(),page.page(),page.size());
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public ReceiveDetailVO detail(long id){
        var u=all();var r=mapper.detail(id);own(r,u);var s=summary(r,overdue.cutoff(clock.now()));
        return new ReceiveDetailVO(s.id(),s.companyId(),s.companyName(),s.trackingNo(),s.studentId(),s.studentName(),s.shelfId(),s.shelfCode(),s.shelfName(),s.status(),s.createdAt(),s.firstNotifiedAt(),s.overdue(),r.address,Boolean.TRUE.equals(r.companyEnabled),BusinessClock.toApiTime(r.pickedUpAt),BusinessClock.toApiTime(r.signedAt),BusinessClock.toApiTime(r.archivedAt),exceptions.activeTypes(id));
    }
    @Override public ReceiveActionVO create(ReceiveCreateDTO dto){
        UserContext.requireRole(UserRole.STAFF);outsideTransaction();
        for(int i=0;i<10;i++){
            try{return tx.create(dto);}catch(DuplicateKeyException e){
                // MySQL identifies the violated index in the exception; never log its value (may be a pickup code).
                var cause=e.getMostSpecificCause();String message=cause.getMessage();
                if(message!=null && message.contains("uq_receive_order_company_id_tracking_no"))throw new BusinessException(ErrorCode.DUPLICATE_IDENTIFIER);
                if(message==null || !message.contains("uq_receive_order_pickup_code"))throw e;
            }
        }
        throw new BusinessException(ErrorCode.PICKUP_CODE_COLLISION);
    }
    @Override public ReceiveActionVO notifyOrder(long id,ActionDTO dto){return tx.notifyOrder(id,dto.remark());}
    @Override @Transactional(readOnly=true)
    public PickupCodeVO pickupCode(long id){var u=UserContext.requireRole(UserRole.STUDENT);var r=mapper.selectById(id);own(r,u);ReceiveTransactions.requireState(r,ReceiveStatus.NOTIFIED);return new PickupCodeVO(IdCodec.formatId(id),r.pickupCode);}
    @Override public ReceiveActionVO pickup(long id,PickupDTO dto){outsideTransaction();var result=tx.pickup(id,dto);if(result.error()!=null)throw result.error();return result.action();}
    @Override public ReceiveActionVO sign(long id,ActionDTO dto){return tx.sign(id,dto.remark());}
    @Override public ReceiveActionVO archive(long id,ActionDTO dto){return tx.archive(id,dto.remark());}
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<ReceiveProgressVO> progress(long id){var u=all();own(mapper.selectById(id),u);return logs.receiveProgress(id).stream().map(r->new ReceiveProgressVO(r.status,BusinessClock.toApiTime(r.occurredAt))).toList();}
    private CurrentUser all(){return UserContext.requireRole(UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN);}
    private void own(ReceiveOrder row,CurrentUser user){if(row==null||(user.role()==UserRole.STUDENT&&row.studentId!=user.id()))throw new BusinessException(ErrorCode.NOT_FOUND);}
    private ReceiveSummaryVO summary(ReceiveOrder r,LocalDateTime cutoff){return new ReceiveSummaryVO(IdCodec.formatId(r.id),IdCodec.formatId(r.companyId),r.companyName,r.trackingNo,IdCodec.formatId(r.studentId),r.studentName,IdCodec.formatId(r.shelfId),r.shelfCode,r.shelfName,r.status,BusinessClock.toApiTime(r.createdAt),BusinessClock.toApiTime(r.firstNotifiedAt),overdue.overdue(r.status,r.firstNotifiedAt,cutoff));}
    private static void outsideTransaction(){if(TransactionSynchronizationManager.isActualTransactionActive())throw new IllegalStateException("Receive orchestration must run outside transaction");}
}
