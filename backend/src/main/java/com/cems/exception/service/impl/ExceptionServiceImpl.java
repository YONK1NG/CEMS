package com.cems.exception.service.impl;

import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.*;
import com.cems.common.time.*;
import com.cems.common.validation.*;
import com.cems.exception.dto.*;
import com.cems.exception.entity.ExceptionOrder;
import com.cems.exception.internal.*;
import com.cems.exception.mapper.*;
import com.cems.exception.service.ExceptionService;
import com.cems.exception.vo.*;
import com.cems.receive.entity.ReceiveOrder;
import com.cems.receive.internal.*;
import com.cems.notification.internal.NotificationWriter;
import com.cems.statuslog.internal.StatusLogPort;
import com.cems.statuslog.mapper.StatusLogMapper;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ExceptionServiceImpl implements ExceptionService {
    private final ExceptionOrderMapper orders;
    private final ExceptionQueryMapper queries;
    private final ReceiveRowAccess rows;
    private final ExceptionParticipant participant;
    private final NotificationWriter notifications;
    private final StatusLogPort logs;
    private final StatusLogMapper progressLogs;
    private final BusinessClock clock;
    private final OverduePolicy overdue;
    public ExceptionServiceImpl(ExceptionOrderMapper orders,ExceptionQueryMapper queries,ReceiveRowAccess rows,
            ExceptionParticipant participant,NotificationWriter notifications,StatusLogPort logs,
            StatusLogMapper progressLogs,BusinessClock clock,OverduePolicy overdue) {
        this.orders=orders;this.queries=queries;this.rows=rows;this.participant=participant;
        this.notifications=notifications;this.logs=logs;this.progressLogs=progressLogs;this.clock=clock;this.overdue=overdue;
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public PageResult<ExceptionVO> list(PageQuery page,String receiveOrderId,String type,String status,String studentId,String from,String to) {
        var user=all();
        if(user.role()==UserRole.STUDENT&&studentId!=null)throw error(ErrorCode.FORBIDDEN);
        Long student=user.role()==UserRole.STUDENT?Long.valueOf(user.id()):optionalId(studentId);
        var range=DateRange.optional(from,to).orElse(null);
        var filter=new ExceptionFilter(optionalId(receiveOrderId),student,
            type==null?null:QueryParams.parseEnum(type,ExceptionType.class).name(),
            status==null?null:QueryParams.parseEnum(status,ExceptionStatus.class).name(),
            range==null?null:range.from(),range==null?null:range.to());
        var p=queries.list(page.<ExceptionOrder>toPage(),filter);
        return new PageResult<>(p.getRecords().stream().map(ExceptionServiceImpl::vo).toList(),p.getTotal(),page.page(),page.size());
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public ExceptionVO detail(long id){return vo(visible(id,all()));}
    @Override @Transactional
    public ExceptionActionVO create(ExceptionCreateDTO dto) {
        var actor=UserContext.requireRole(UserRole.STAFF);
        long parent=IdCodec.parseId(dto.receiveOrderId());
        var type=QueryParams.parseEnum(dto.type(),ExceptionType.class);
        String reason=BusinessInputs.text(dto.reason(),500);
        var r=rows.lockById(parent);
        var active=participant.lockByReceive(parent);
        var now=clock.now();
        if(type==ExceptionType.ADDRESS_ERROR)requireAddressState(r);
        else {
            if(!"NOTIFIED".equals(r.status))throw error(ErrorCode.INVALID_STATE);
            if(!overdue.overdue(r.status,r.firstNotifiedAt,overdue.cutoff(now)))throw error(ErrorCode.NOT_OVERDUE);
        }
        if(active.stream().anyMatch(e->type.name().equals(e.type)))throw error(ErrorCode.ACTIVE_EXCEPTION_EXISTS);
        var e=new ExceptionOrder();e.receiveOrderId=parent;e.type=type.name();e.status="OPEN";e.reason=reason;e.openedBy=actor.id();e.openedAt=now;
        try {BusinessInputs.changed(orders.insert(e));}
        catch(DuplicateKeyException ex){String message=ex.getMostSpecificCause().getMessage();if(message!=null&&message.contains("uq_exception_order_receive_order_id_type_active_flag"))throw error(ErrorCode.ACTIVE_EXCEPTION_EXISTS);throw ex;}
        if(e.id==null)throw new IllegalStateException("Exception ID missing");
        BusinessInputs.changed(orders.record(e.id,"REGISTER",actor.id(),now,reason));
        logs.appendException(e.id,null,ExceptionStatus.OPEN,ExceptionAction.REGISTER,actor.id(),now,"异常登记");
        return action(e.id,ExceptionStatus.OPEN,now);
    }
    @Override @Transactional
    public ExceptionActionVO start(long id,ActionDTO dto) {
        var actor=UserContext.requireRole(UserRole.STAFF);String note=BusinessInputs.remark(dto.remark(),"开始处理异常");
        var locked=lock(id);requireStatus(locked.target(),ExceptionStatus.OPEN);var now=clock.now();
        BusinessInputs.changed(orders.start(id));BusinessInputs.changed(orders.record(id,"START",actor.id(),now,note));
        logs.appendException(id,ExceptionStatus.OPEN,ExceptionStatus.PROCESSING,ExceptionAction.START,actor.id(),now,note);
        return action(id,ExceptionStatus.PROCESSING,now);
    }
    @Override @Transactional
    public ExceptionActionVO remind(long id,ActionDTO dto) {
        var actor=UserContext.requireRole(UserRole.STAFF);String note=BusinessInputs.remark(dto.remark(),"超期取件提醒");
        var locked=lock(id);requireType(locked.target(),ExceptionType.OVERDUE);requireStatus(locked.target(),ExceptionStatus.PROCESSING);
        var r=locked.parent();if(!"NOTIFIED".equals(r.status))throw error(ErrorCode.INVALID_STATE);
        participant.requireNoAddressError(locked.active());var now=clock.now();
        long notification=notifications.createNotification(r.id,r.studentId,NotificationKind.OVERDUE_REMINDER,actor.id(),now);
        BusinessInputs.changed(queries.linkedRecord(id,"REMIND",actor.id(),now,note,null,null,notification));
        // Reminder is a business record, not a status transition.
        return action(id,ExceptionStatus.PROCESSING,now);
    }
    @Override @Transactional
    public ExceptionActionVO resolveAddress(long id,AddressResolveDTO dto) {
        var actor=UserContext.requireRole(UserRole.ADMIN);
        String address=BusinessInputs.text(dto.newAddress(),255),summary=BusinessInputs.text(dto.resultSummary(),255),note=BusinessInputs.text(dto.remark(),500);
        var locked=lock(id);requireType(locked.target(),ExceptionType.ADDRESS_ERROR);requireStatus(locked.target(),ExceptionStatus.PROCESSING);
        var r=locked.parent();requireAddressState(r);
        if(!queries.addressDiffers(r.address,address))throw error(ErrorCode.INVALID_PARAMETER);
        var now=clock.now();rows.updateAddress(r.id,address);BusinessInputs.changed(orders.resolve(id,actor.id(),now,summary));
        Long notification="NOTIFIED".equals(r.status)?notifications.createNotification(r.id,r.studentId,NotificationKind.ADDRESS_UPDATED,actor.id(),now):null;
        BusinessInputs.changed(queries.linkedRecord(id,"CORRECT_ADDRESS",actor.id(),now,note,r.address,address,notification));
        logs.appendException(id,ExceptionStatus.PROCESSING,ExceptionStatus.RESOLVED,ExceptionAction.CORRECT_ADDRESS,actor.id(),now,note);
        return action(id,ExceptionStatus.RESOLVED,now);
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public PageResult<ExceptionRecordVO> records(long id,PageQuery page) {
        visible(id,UserContext.requireRole(UserRole.STAFF,UserRole.ADMIN));
        var p=queries.records(page.<ExceptionRecordRow>toPage(),id);
        return new PageResult<>(p.getRecords().stream().map(r->new ExceptionRecordVO(IdCodec.formatId(r.id),r.action,IdCodec.formatId(r.actorId),BusinessClock.toApiTime(r.occurredAt),r.remark,r.oldAddress,r.newAddress,r.notificationId==null?null:IdCodec.formatId(r.notificationId))).toList(),p.getTotal(),page.page(),page.size());
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<ExceptionProgressVO> progress(long id){visible(id,all());return progressLogs.exceptionProgress(id).stream().map(r->new ExceptionProgressVO(r.status,BusinessClock.toApiTime(r.occurredAt))).toList();}
    // Parent link is immutable. The first lookup is non-locking; all decisions use current locking reads.
    private Locked lock(long id){
        Long parent=queries.parentId(id);if(parent==null)throw error(ErrorCode.NOT_FOUND);
        var r=rows.lockById(parent);var active=participant.lockByReceive(parent);
        var target=active.stream().filter(e->e.id.longValue()==id).findFirst().orElseThrow(()->error(ErrorCode.INVALID_STATE));
        return new Locked(r,active,target);
    }
    private record Locked(ReceiveOrder parent,List<ExceptionOrder> active,ExceptionOrder target){}
    private ExceptionOrder visible(long id,CurrentUser user){var e=queries.visible(id,user.role()==UserRole.STUDENT?Long.valueOf(user.id()):null);if(e==null)throw error(ErrorCode.NOT_FOUND);return e;}
    private static CurrentUser all(){return UserContext.requireRole(UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN);}
    private static Long optionalId(String id){return id==null?null:Long.valueOf(IdCodec.parseId(id));}
    private static void requireAddressState(ReceiveOrder r){if(!"IN_STOCK".equals(r.status)&&!"NOTIFIED".equals(r.status))throw error(ErrorCode.INVALID_STATE);}
    private static void requireStatus(ExceptionOrder e,ExceptionStatus status){if(!status.name().equals(e.status))throw error(ErrorCode.INVALID_STATE);}
    private static void requireType(ExceptionOrder e,ExceptionType type){if(!type.name().equals(e.type))throw error(ErrorCode.INVALID_STATE);}
    private static BusinessException error(ErrorCode code){return new BusinessException(code);}
    private static ExceptionActionVO action(long id,ExceptionStatus status,LocalDateTime now){return new ExceptionActionVO(IdCodec.formatId(id),status.name(),BusinessClock.toApiTime(now));}
    private static ExceptionVO vo(ExceptionOrder e){return new ExceptionVO(IdCodec.formatId(e.id),IdCodec.formatId(e.receiveOrderId),e.type,e.status,BusinessClock.toApiTime(e.openedAt),BusinessClock.toApiTime(e.resolvedAt),e.resultSummary);}
}
