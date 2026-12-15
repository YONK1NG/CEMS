package com.cems.notification.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("notification")
public class Notification {
    @TableId(type=IdType.AUTO) public Long id;
    public Long receiveOrderId;
    public Long recipientId;
    public String kind;
    public String title;
    public String content;
    public Long createdBy;
    public LocalDateTime createdAt;
    public LocalDateTime readAt;
}
