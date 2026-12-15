package com.cems.notification.internal;

import com.cems.notification.entity.Notification;
import com.cems.notification.mapper.NotificationMapper;
import com.cems.common.enums.NotificationKind;
import com.cems.common.validation.BusinessInputs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.LocalDateTime;
@Service
@Transactional(propagation=Propagation.MANDATORY)
public class NotificationWriter {
    private final NotificationMapper mapper;
    public NotificationWriter(NotificationMapper mapper){this.mapper=mapper;}
    public long createNotification(long receiveId,long studentId,NotificationKind kind,long actor,LocalDateTime now){
        Notification n=new Notification(); n.receiveOrderId=receiveId;n.recipientId=studentId;n.kind=kind.name();n.createdBy=actor;n.createdAt=now;
        n.title=switch(kind){case FIRST->"取件通知";case OVERDUE_REMINDER->"超期取件提醒";case ADDRESS_UPDATED->"地址更新通知";};
        n.content=switch(kind){case FIRST->"您的包裹已入库，请登录查看包裹详情。";case OVERDUE_REMINDER->"您的包裹已超期，请登录查看详情并尽快取件。";case ADDRESS_UPDATED->"您的包裹地址已更新，请登录查看详情。";};
        BusinessInputs.changed(mapper.insert(n)); if(n.id==null)throw new IllegalStateException("Notification ID missing");return n.id;
    }
}
