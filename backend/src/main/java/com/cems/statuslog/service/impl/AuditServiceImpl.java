package com.cems.statuslog.service.impl;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.UserContext;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.*;
import com.cems.statuslog.internal.AuditLogRow;
import com.cems.statuslog.mapper.AuditQueryMapper;
import com.cems.statuslog.service.AuditService;
import com.cems.statuslog.vo.AuditLogVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class AuditServiceImpl implements AuditService {
    private final AuditQueryMapper mapper;
    public AuditServiceImpl(AuditQueryMapper mapper) { this.mapper = mapper; }
    @Override @Transactional(readOnly=true, isolation=Isolation.REPEATABLE_READ)
    public PageResult<AuditLogVO> list(BusinessType type, long id, PageQuery page) {
        UserContext.requireRole(UserRole.STAFF, UserRole.ADMIN);
        long exists = switch(type) {
            case RECEIVE -> mapper.receiveExists(id);
            case SEND -> mapper.sendExists(id);
            case EXCEPTION -> mapper.exceptionExists(id);
        };
        if (exists == 0) throw new BusinessException(ErrorCode.NOT_FOUND);
        var p = switch(type) {
            case RECEIVE -> mapper.receiveLogs(page.<AuditLogRow>toPage(),id);
            case SEND -> mapper.sendLogs(page.<AuditLogRow>toPage(),id);
            case EXCEPTION -> mapper.exceptionLogs(page.<AuditLogRow>toPage(),id);
        };
        return new PageResult<>(p.getRecords().stream().map(r -> toVO(type,r)).toList(),p.getTotal(),page.page(),page.size());
    }
    private static AuditLogVO toVO(BusinessType type, AuditLogRow r) {
        return new AuditLogVO(IdCodec.formatId(r.id),type.name(),IdCodec.formatId(r.businessId),
                r.fromStatus,r.toStatus,r.action,IdCodec.formatId(r.actorId),BusinessClock.toApiTime(r.occurredAt),r.remark);
    }
}
