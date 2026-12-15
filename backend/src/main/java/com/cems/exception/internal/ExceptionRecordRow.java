package com.cems.exception.internal;
import java.time.LocalDateTime;
public class ExceptionRecordRow {
    public Long id,actorId,notificationId;
    public String action,remark,oldAddress,newAddress;
    public LocalDateTime occurredAt;
}
