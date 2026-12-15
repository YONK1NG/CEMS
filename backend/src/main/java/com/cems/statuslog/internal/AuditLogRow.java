package com.cems.statuslog.internal;
import java.time.LocalDateTime;
public class AuditLogRow {
    public long id;
    public long businessId;
    public String fromStatus;
    public String toStatus;
    public String action;
    public long actorId;
    public LocalDateTime occurredAt;
    public String remark;
}
