package com.cems.send.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
@JsonInclude(JsonInclude.Include.ALWAYS)
public record SendRecordVO(String id, String action, String actorId, String occurredAt, String remark, Boolean physicalReceived, Boolean parcelReturned) {}
