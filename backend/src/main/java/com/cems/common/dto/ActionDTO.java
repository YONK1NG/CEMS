package com.cems.common.dto;

import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
public class ActionDTO {
    private String remark;
    public ActionDTO(){}
    @JsonSetter(value="remark",nulls=Nulls.FAIL) public void setRemark(String remark){this.remark=remark;}
    public String remark(){return remark;}
    public String getRemark(){return remark;}
}
