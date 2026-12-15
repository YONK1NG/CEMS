package com.cems.send.dto;

import com.cems.common.dto.ActionDTO;
import com.fasterxml.jackson.annotation.*;
import jakarta.validation.constraints.NotBlank;
public class SendCollectDTO extends ActionDTO {
    @NotBlank private String trackingNo;
    @JsonSetter(value="trackingNo",nulls=Nulls.FAIL) public void setTrackingNo(String value) { this.trackingNo=value; }
    public String trackingNo() { return trackingNo; }
    public String getTrackingNo() { return trackingNo; }
}
