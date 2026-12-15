package com.cems.send.internal;
import java.time.LocalDateTime;
public record SendFilter(Long studentId,Long companyId,String status,String trackingNo,LocalDateTime from,LocalDateTime to) {}
