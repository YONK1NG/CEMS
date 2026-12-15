package com.cems.receive.internal;

import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.security.UserContext;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.*;
import com.cems.receive.dto.*;
import com.cems.receive.entity.*;
import com.cems.receive.mapper.*;
import com.cems.receive.vo.ReceiveActionVO;
import com.cems.user.internal.StudentAccess;
import com.cems.masterdata.internal.*;
import com.cems.exception.internal.ExceptionParticipant;
import com.cems.notification.internal.NotificationWriter;
import com.cems.statuslog.internal.StatusLogPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.security.SecureRandom;
import java.util.Locale;
@Service
public class ReceiveTransactions {
    private final ReceiveMapper mapper;private final PickupAttemptMapper attempts;private final ReceiveRowAccess rows;
    private final StudentAccess students;private final CompanyAccess companies;private final ShelfAccess shelves;
    private final ExceptionParticipant exceptions;private final NotificationWriter notifications;private final StatusLogPort logs;private final BusinessClock clock;
    private final SecureRandom random=new SecureRandom();
    public ReceiveTransactions(ReceiveMapper mapper,PickupAttemptMapper attempts,ReceiveRowAccess rows,StudentAccess students,CompanyAccess companies,ShelfAccess shelves,ExceptionParticipant exceptions,NotificationWriter notifications,StatusLogPort logs,BusinessClock clock){
        this.mapper=mapper;this.attempts=attempts;this.rows=rows;this.students=students;this.companies=companies;this.shelves=shelves;this.exceptions=exceptions;this.notifications=notifications;this.logs=logs;this.clock=clock;
    }
    @Transactional
    public ReceiveActionVO create(ReceiveCreateDTO dto){
        var actor=UserContext.requireRole(UserRole.STAFF);
        long studentId=IdCodec.parseId(dto.studentId()),companyId=IdCodec.parseId(dto.companyId()),shelfId=IdCodec.parseId(dto.shelfId());
        String tracking=BusinessInputs.tracking(dto.trackingNo()),address=BusinessInputs.text(dto.address(),255);
        var student=students.lockEnabledStudent(studentId);var company=companies.lockEnabledCompany(companyId);var shelf=shelves.lockEnabledShelf(shelfId);
        ReceiveOrder r=new ReceiveOrder();r.studentId=student.id();r.studentName=student.displayName();r.companyId=company.id();r.companyName=company.name();r.shelfId=shelf.id();r.shelfCode=shelf.code();r.shelfName=shelf.name();r.trackingNo=tracking;r.address=address;r.status="IN_STOCK";r.pickupCode=String.format(Locale.ROOT,"%06d",random.nextInt(1_000_000));r.createdBy=actor.id();r.createdAt=clock.now();
        BusinessInputs.changed(mapper.insert(r));if(r.id==null)throw new IllegalStateException("Receive ID missing");
        logs.appendReceive(r.id,null,ReceiveStatus.IN_STOCK,ReceiveAction.CREATE,actor.id(),r.createdAt,"包裹入库");return action(r.id,ReceiveStatus.IN_STOCK,r.createdAt);
    }
    @Transactional
    public ReceiveActionVO notifyOrder(long id,String remark){
        var actor=UserContext.requireRole(UserRole.STAFF);String note=BusinessInputs.remark(remark,"首次通知");
        var r=rows.lockById(id);requireState(r,ReceiveStatus.IN_STOCK);var active=exceptions.lockByReceive(id);exceptions.requireNoAddressError(active);
        var now=clock.now();BusinessInputs.changed(mapper.notifyOrder(id,now));notifications.createNotification(id,r.studentId,NotificationKind.FIRST,actor.id(),now);
        logs.appendReceive(id,ReceiveStatus.IN_STOCK,ReceiveStatus.NOTIFIED,ReceiveAction.NOTIFY,actor.id(),now,note);return action(id,ReceiveStatus.NOTIFIED,now);
    }
    public record PickupOutcome(ReceiveActionVO action,BusinessException error){}
    // Return an error value, never throw it inside this transaction: counters must commit.
    @Transactional
    public PickupOutcome pickup(long id,PickupDTO dto){
        var actor=UserContext.requireRole(UserRole.STAFF);String code=BusinessInputs.pickupCode(dto.pickupCode()),note=BusinessInputs.remark(dto.remark(),"取件核验完成");
        var r=rows.lockById(id);requireState(r,ReceiveStatus.NOTIFIED);var active=exceptions.lockByReceive(id);exceptions.requireNoAddressError(active);
        var a=attempts.lock(id,actor.id());var now=clock.now();
        var d=PickupPolicy.evaluate(a==null?0:a.failedCount,a==null?null:a.lastFailedAt,a==null?null:a.lockedUntil,now,code.equals(r.pickupCode));
        if(d.persist() && (a!=null || !d.success())){
            if(a==null){a=new PickupAttempt();a.receiveOrderId=id;a.staffId=actor.id();a.failedCount=d.failedCount();a.lastFailedAt=d.lastFailedAt();a.lockedUntil=d.lockedUntil();a.updatedAt=now;BusinessInputs.changed(attempts.insert(a));}
            else BusinessInputs.changed(attempts.updateAttempt(a.id,d.failedCount(),d.lastFailedAt(),d.lockedUntil(),now));
        }
        if(!d.success())return new PickupOutcome(null,d.remainingSeconds()>0?BusinessException.pickupLocked(d.lockedUntil(),d.remainingSeconds()):BusinessException.pickupWrong(5-d.failedCount()));
        BusinessInputs.changed(mapper.pickup(id));BusinessInputs.changed(mapper.insertPickup(id,actor.id(),now));
        exceptions.resolveOverdueAfterPickup(active,actor.id(),now);
        logs.appendReceive(id,ReceiveStatus.NOTIFIED,ReceiveStatus.PICKED_UP,ReceiveAction.PICKUP,actor.id(),now,note);
        return new PickupOutcome(action(id,ReceiveStatus.PICKED_UP,now),null);
    }
    @Transactional
    public ReceiveActionVO sign(long id,String remark){
        var actor=UserContext.requireRole(UserRole.STUDENT);String note=BusinessInputs.remark(remark,"学生确认签收");var r=rows.lockById(id);
        if(r.studentId!=actor.id())throw new BusinessException(ErrorCode.NOT_FOUND);
        requireState(r,ReceiveStatus.PICKED_UP);exceptions.lockByReceive(id);var now=clock.now();
        BusinessInputs.changed(mapper.sign(id));BusinessInputs.changed(mapper.signPickup(id,actor.id(),now));logs.appendReceive(id,ReceiveStatus.PICKED_UP,ReceiveStatus.SIGNED,ReceiveAction.SIGN,actor.id(),now,note);return action(id,ReceiveStatus.SIGNED,now);
    }
    @Transactional
    public ReceiveActionVO archive(long id,String remark){
        var actor=UserContext.requireRole(UserRole.ADMIN);String note=BusinessInputs.remark(remark,"管理员归档");var r=rows.lockById(id);requireState(r,ReceiveStatus.SIGNED);exceptions.lockByReceive(id);var now=clock.now();
        BusinessInputs.changed(mapper.archive(id,actor.id(),now));logs.appendReceive(id,ReceiveStatus.SIGNED,ReceiveStatus.ARCHIVED,ReceiveAction.ARCHIVE,actor.id(),now,note);return action(id,ReceiveStatus.ARCHIVED,now);
    }
    public static void requireState(ReceiveOrder r,ReceiveStatus expected){if(!expected.name().equals(r.status))throw new BusinessException(ErrorCode.INVALID_STATE);}
    private static ReceiveActionVO action(long id,ReceiveStatus status,LocalDateTime now){return new ReceiveActionVO(IdCodec.formatId(id),status.name(),BusinessClock.toApiTime(now));}
}
