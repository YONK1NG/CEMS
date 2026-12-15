package com.cems.send.internal;
import java.time.LocalDateTime;
public class SendRecordRow {
    public Long id, actorId;
    public String action, remark;
    public LocalDateTime occurredAt;
    public Boolean physicalReceived, parcelReturned;
}
