package com.cems.send.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
@JsonInclude(JsonInclude.Include.ALWAYS)
public record SendDetailVO(String id, String studentId, String companyId, String companyName, String status, String trackingNo, String createdAt, String dispatchedAt, String senderName, String senderPhone, String senderAddress, String recipientName, String recipientPhone, String recipientAddress, String itemDescription, String weightKg, String fee) {}
