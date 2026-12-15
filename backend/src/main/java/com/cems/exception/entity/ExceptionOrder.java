package com.cems.exception.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("exception_order")
public class ExceptionOrder {
    @TableId(type=IdType.AUTO) public Long id;
    public Long receiveOrderId;
    public String type;
    public String status;
    public String reason;
    public Long openedBy;
    public LocalDateTime openedAt;
    public Long resolvedBy;
    public LocalDateTime resolvedAt;
    public String resultSummary;
}
