package com.cems.exception.internal;
import java.time.LocalDateTime;
public record ExceptionFilter(Long receiveOrderId,Long studentId,String type,String status,LocalDateTime from,LocalDateTime to) {}
