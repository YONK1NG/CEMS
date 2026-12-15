package com.cems.masterdata.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("shelf")
public class Shelf {
    @TableId(type = IdType.AUTO) public Long id;
    public String code;
    public String name;
    public Boolean enabled;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
