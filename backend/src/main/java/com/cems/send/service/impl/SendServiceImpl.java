package com.cems.send.service.impl;

import com.cems.common.dto.ActionDTO;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.*;
import com.cems.common.time.*;
import com.cems.common.validation.*;
import com.cems.masterdata.internal.CompanyAccess;
import com.cems.user.internal.StudentAccess;
import com.cems.statuslog.internal.StatusLogPort;
import com.cems.statuslog.mapper.StatusLogMapper;
import com.cems.send.dto.*;
import com.cems.send.entity.SendOrder;
import com.cems.send.internal.*;
import com.cems.send.mapper.SendMapper;
import com.cems.send.service.SendService;
import com.cems.send.vo.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
public class SendServiceImpl implements SendService {
    private final SendMapper mapper;
    private final StudentAccess students;
    private final CompanyAccess companies;
    private final StatusLogPort logs;
    private final StatusLogMapper logMapper;
    private final BusinessClock clock;
    public SendServiceImpl(SendMapper mapper,StudentAccess students,CompanyAccess companies,StatusLogPort logs,StatusLogMapper logMapper,BusinessClock clock) {
        this.mapper=mapper; this.students=students; this.companies=companies; this.logs=logs; this.logMapper=logMapper; this.clock=clock;
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public PageResult<SendSummaryVO> list(PageQuery page,String status,String companyId,String studentId,String trackingNo,String from,String to) {
        var user=all();
        if(user.role()==UserRole.STUDENT && studentId!=null) throw new BusinessException(ErrorCode.FORBIDDEN);
        Long student=user.role()==UserRole.STUDENT?Long.valueOf(user.id()):(studentId==null?null:Long.valueOf(IdCodec.parseId(studentId)));
        var range=DateRange.optional(from,to).orElse(null);
        var filter=new SendFilter(student,companyId==null?null:IdCodec.parseId(companyId),status==null?null:QueryParams.parseEnum(status,SendStatus.class).name(),trackingNo==null?null:BusinessInputs.tracking(trackingNo),range==null?null:range.from(),range==null?null:range.to());
        var p=mapper.list(page.<SendOrder>toPage(),filter);
        return new PageResult<>(p.getRecords().stream().map(SendServiceImpl::summary).toList(),p.getTotal(),page.page(),page.size());
    }
    @Override @Transactional(readOnly=true)
    public SendDetailVO detail(long id) {
        var user=all();var r=mapper.selectById(id); own(r,user);var s=summary(r);
        return new SendDetailVO(s.id(),s.studentId(),s.companyId(),s.companyName(),s.status(),s.trackingNo(),s.createdAt(),s.dispatchedAt(),r.senderName,r.senderPhone,r.senderAddress,r.recipientName,r.recipientPhone,r.recipientAddress,r.itemDescription,decimal(r.weightKg,3),decimal(r.fee,2));
    }
    @Override @Transactional
    public SendActionVO create(SendCreateDTO dto) {
        var user=UserContext.requireRole(UserRole.STUDENT);long companyId=IdCodec.parseId(dto.companyId());
        SendOrder r=new SendOrder();
        r.senderName=BusinessInputs.text(dto.senderName(),64);r.senderPhone=SendPolicy.phone(dto.senderPhone());r.senderAddress=BusinessInputs.text(dto.senderAddress(),255);
        r.recipientName=BusinessInputs.text(dto.recipientName(),64);r.recipientPhone=SendPolicy.phone(dto.recipientPhone());r.recipientAddress=BusinessInputs.text(dto.recipientAddress(),255);r.itemDescription=BusinessInputs.text(dto.itemDescription(),255);
        var student=students.lockEnabledStudent(user.id());var company=companies.lockEnabledCompany(companyId);
        r.studentId=student.id();r.companyId=company.id();r.companyName=company.name();r.status=SendStatus.PENDING.name();r.createdAt=clock.now();
        BusinessInputs.changed(mapper.insert(r));if(r.id==null)throw new IllegalStateException("Send ID missing");
        return append(r.id,null,SendStatus.PENDING,SendAction.SUBMIT,user.id(),r.createdAt,"学生提交寄件申请",null,null);
    }
    @Override @Transactional
    public SendActionVO accept(long id,ActionDTO dto) {
        return simple(id,SendAction.ACCEPT,UserRole.STAFF,BusinessInputs.remark(dto.remark(),"员工受理寄件"));
    }
    @Override @Transactional
    public SendActionVO verifyOrder(long id,SendVerifyDTO dto) {
        var user=UserContext.requireRole(UserRole.STAFF);
        var weight=DecimalValidator.parseWeight(dto.weightKg());var fee=DecimalValidator.parseFee(dto.fee());String note=BusinessInputs.remark(dto.remark(),"重量及费用核验");
        var r=locked(id,user);var from=SendStatus.valueOf(r.status);var to=SendPolicy.target(from,SendAction.VERIFY);var now=clock.now();
        BusinessInputs.changed(mapper.verifyOrder(id,weight,fee));
        return append(id,from,to,SendAction.VERIFY,user.id(),now,note,null,null);
    }
    @Override @Transactional
    public SendActionVO collect(long id,SendCollectDTO dto) {
        var user=UserContext.requireRole(UserRole.STAFF);String tracking=BusinessInputs.tracking(dto.trackingNo()),note=BusinessInputs.remark(dto.remark(),"确认揽收实物");
        var r=locked(id,user);var from=SendStatus.valueOf(r.status);var to=SendPolicy.target(from,SendAction.COLLECT);var now=clock.now();
        try { BusinessInputs.changed(mapper.collect(id,tracking)); }
        catch(DuplicateKeyException ex) {
            String message=ex.getMostSpecificCause().getMessage();
            if(message!=null && message.contains("uq_send_order_company_id_tracking_no")) throw new BusinessException(ErrorCode.DUPLICATE_IDENTIFIER);
            throw ex;
        }
        return append(id,from,to,SendAction.COLLECT,user.id(),now,note,null,null);
    }
    @Override @Transactional
    public SendActionVO dispatch(long id,ActionDTO dto) {
        var user=UserContext.requireRole(UserRole.STAFF);String note=BusinessInputs.remark(dto.remark(),"驿站完成寄出");
        var r=locked(id,user);var from=SendStatus.valueOf(r.status);var to=SendPolicy.target(from,SendAction.DISPATCH);var now=clock.now();
        BusinessInputs.changed(mapper.dispatch(id,now));return append(id,from,to,SendAction.DISPATCH,user.id(),now,note,null,null);
    }
    @Override @Transactional
    public SendActionVO cancel(long id,ReasonDTO dto) {
        return simple(id,SendAction.CANCEL,UserRole.STUDENT,BusinessInputs.text(dto.reason(),500));
    }
    @Override @Transactional
    public SendActionVO reject(long id,SendRejectDTO dto) {
        var user=UserContext.requireRole(UserRole.STAFF);String note=BusinessInputs.text(dto.reason(),500);
        var r=locked(id,user);var from=SendStatus.valueOf(r.status);var to=SendPolicy.target(from,SendAction.REJECT);
        SendPolicy.rejection(from,dto.physicalReceived(),dto.parcelReturned());var now=clock.now();
        BusinessInputs.changed(mapper.transition(id,from.name(),to.name()));
        return append(id,from,to,SendAction.REJECT,user.id(),now,note,dto.physicalReceived(),dto.parcelReturned());
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public List<SendProgressVO> progress(long id) {
        var user=all();own(mapper.selectById(id),user);
        return logMapper.sendProgress(id).stream().map(r->new SendProgressVO(r.status,BusinessClock.toApiTime(r.occurredAt))).toList();
    }
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public PageResult<SendRecordVO> records(long id,PageQuery page) {
        var user=UserContext.requireRole(UserRole.STAFF,UserRole.ADMIN);own(mapper.selectById(id),user);
        var p=mapper.records(page.<SendRecordRow>toPage(),id);
        return new PageResult<>(p.getRecords().stream().map(r->new SendRecordVO(IdCodec.formatId(r.id),r.action,IdCodec.formatId(r.actorId),BusinessClock.toApiTime(r.occurredAt),r.remark,r.physicalReceived,r.parcelReturned)).toList(),p.getTotal(),page.page(),page.size());
    }
    private SendActionVO simple(long id,SendAction action,UserRole role,String note) {
        var user=UserContext.requireRole(role);var r=locked(id,user);var from=SendStatus.valueOf(r.status);var to=SendPolicy.target(from,action);var now=clock.now();
        BusinessInputs.changed(mapper.transition(id,from.name(),to.name()));return append(id,from,to,action,user.id(),now,note,null,null);
    }
    private SendActionVO append(long id,SendStatus from,SendStatus to,SendAction action,long actor,LocalDateTime now,String note,Boolean received,Boolean returned) {
        BusinessInputs.changed(mapper.record(id,action.name(),actor,now,note,received,returned));
        logs.appendSend(id,from,to,action,actor,now,note);
        return new SendActionVO(IdCodec.formatId(id),to.name(),BusinessClock.toApiTime(now));
    }
    private SendOrder locked(long id,CurrentUser user) { var r=mapper.lockById(id);own(r,user);return r; }
    private static CurrentUser all() { return UserContext.requireRole(UserRole.STUDENT,UserRole.STAFF,UserRole.ADMIN); }
    private static void own(SendOrder row,CurrentUser user) { if(row==null || (user.role()==UserRole.STUDENT && row.studentId!=user.id())) throw new BusinessException(ErrorCode.NOT_FOUND); }
    private static String decimal(BigDecimal n,int scale) { return n==null?null:n.setScale(scale).toPlainString(); }
    private static SendSummaryVO summary(SendOrder r) { return new SendSummaryVO(IdCodec.formatId(r.id),IdCodec.formatId(r.studentId),IdCodec.formatId(r.companyId),r.companyName,r.status,r.trackingNo,BusinessClock.toApiTime(r.createdAt),BusinessClock.toApiTime(r.dispatchedAt)); }
}
