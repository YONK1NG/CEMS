package com.cems.receive.internal;

import java.time.LocalDateTime;
public record ReceiveFilter(Long studentId,Long companyId,String status,String trackingNo,Boolean overdue,LocalDateTime cutoff,LocalDateTime from,LocalDateTime to) {}
