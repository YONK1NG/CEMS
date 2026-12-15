package com.cems.receive.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("pickup_attempt")
public class PickupAttempt {
    @TableId(type=IdType.AUTO) public Long id;
    public Long receiveOrderId;
    public Long staffId;
    public Integer failedCount;
    public LocalDateTime lastFailedAt;
    public LocalDateTime lockedUntil;
    public LocalDateTime updatedAt;
}
