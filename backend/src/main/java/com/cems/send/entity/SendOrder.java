package com.cems.send.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
import java.math.BigDecimal;
@TableName("send_order")
public class SendOrder {
    @TableId(type=IdType.AUTO) public Long id;
    public Long studentId, companyId;
    public String companyName, senderName, senderPhone, senderAddress, recipientName, recipientPhone, recipientAddress, itemDescription, status, trackingNo;
    public BigDecimal weightKg, fee;
    public LocalDateTime createdAt, dispatchedAt;
}
