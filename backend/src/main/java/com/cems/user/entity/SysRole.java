package com.cems.user.entity;
import com.baomidou.mybatisplus.annotation.*;
@TableName("sys_role")
public class SysRole {
    @TableId(type = IdType.AUTO) public Long id;
    public String code;
    public String name;
}
