package com.cems.send.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
@JsonInclude(JsonInclude.Include.ALWAYS)
public record SendProgressVO(String status, String occurredAt) {}
