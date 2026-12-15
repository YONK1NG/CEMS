package com.cems.send.dto;

import com.cems.common.dto.ActionDTO;
import com.fasterxml.jackson.annotation.*;
import jakarta.validation.constraints.NotBlank;
public class SendVerifyDTO extends ActionDTO {
    @NotBlank private String weightKg;
    @JsonSetter(value="weightKg",nulls=Nulls.FAIL) public void setWeightKg(String value) { this.weightKg=value; }
    public String weightKg() { return weightKg; }
    public String getWeightKg() { return weightKg; }
    @NotBlank private String fee;
    @JsonSetter(value="fee",nulls=Nulls.FAIL) public void setFee(String value) { this.fee=value; }
    public String fee() { return fee; }
    public String getFee() { return fee; }
}
