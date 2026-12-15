package com.cems.user.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("sys_user")
public class SysUser {
    @TableId(type = IdType.AUTO) public Long id;
    public Long roleId;
    public String username;
    public String passwordHash;
    public String displayName;
    public Boolean enabled;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
}
