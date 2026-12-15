package com.cems.receive.dto;

import jakarta.validation.constraints.NotBlank;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
public class PickupDTO {
    @NotBlank private String pickupCode;
    private String remark;
    public PickupDTO(){}
    @JsonSetter(value="pickupCode",nulls=Nulls.FAIL) public void setPickupCode(String code){this.pickupCode=code;}
    @JsonSetter(value="remark",nulls=Nulls.FAIL) public void setRemark(String remark){this.remark=remark;}
    public String pickupCode(){return pickupCode;}
    public String remark(){return remark;}
    public String getRemark(){return remark;}
    public String getPickupCode(){return pickupCode;}
}
