package com.cems.statuslog.vo;
import com.fasterxml.jackson.annotation.JsonInclude;
@JsonInclude(JsonInclude.Include.ALWAYS)
public record AuditLogVO(String id, String businessType, String businessId, String fromStatus,
        String toStatus, String action, String actorId, String occurredAt, String remark) {}
