package com.cems.send.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
@JsonInclude(JsonInclude.Include.ALWAYS)
public record SendSummaryVO(String id, String studentId, String companyId, String companyName, String status, String trackingNo, String createdAt, String dispatchedAt) {}
