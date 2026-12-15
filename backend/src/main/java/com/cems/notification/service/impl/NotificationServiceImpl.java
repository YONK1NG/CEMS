package com.cems.notification.service.impl;

import com.cems.notification.service.NotificationService;
import com.cems.notification.entity.Notification;
import com.cems.notification.mapper.NotificationMapper;
import com.cems.notification.vo.*;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.UserContext;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class NotificationServiceImpl implements NotificationService {
    private final NotificationMapper mapper;private final BusinessClock clock;
    public NotificationServiceImpl(NotificationMapper mapper,BusinessClock clock){this.mapper=mapper;this.clock=clock;}
    @Override @Transactional(readOnly=true,isolation=Isolation.REPEATABLE_READ)
    public PageResult<NotificationVO> list(PageQuery page,Boolean unread){
        long owner=UserContext.requireRole(UserRole.STUDENT).id();
        var p=mapper.list(page.<Notification>toPage(),owner,unread);
        return new PageResult<>(p.getRecords().stream().map(n->new NotificationVO(IdCodec.formatId(n.id),IdCodec.formatId(n.receiveOrderId),n.kind,n.title,n.content,BusinessClock.toApiTime(n.createdAt),BusinessClock.toApiTime(n.readAt))).toList(),p.getTotal(),page.page(),page.size());
    }
    @Override @Transactional
    public ReadVO read(long id){
        long owner=UserContext.requireRole(UserRole.STUDENT).id();var n=mapper.lockOwned(id,owner);
        if(n==null)throw new BusinessException(ErrorCode.NOT_FOUND);
        if(n.readAt==null){var now=clock.now();if(now.isBefore(n.createdAt))now=n.createdAt;BusinessInputs.changed(mapper.markRead(id,owner,now));n.readAt=now;}
        return new ReadVO(IdCodec.formatId(id),BusinessClock.toApiTime(n.readAt));
    }
}
