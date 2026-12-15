package com.cems.masterdata.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("express_company")
public class ExpressCompany {
    @TableId(type = IdType.AUTO) public Long id;
    public String code;
    public String name;
    public Boolean enabled;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
