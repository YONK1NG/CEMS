package com.cems.receive.entity;
import com.baomidou.mybatisplus.annotation.*;
import java.time.LocalDateTime;
@TableName("receive_order")
public class ReceiveOrder {
    @TableId(type=IdType.AUTO) public Long id;
    public Long companyId;
    public String companyName;
    public String trackingNo;
    public Long studentId;
    public String studentName;
    public String address;
    public Long shelfId;
    public String shelfCode;
    public String shelfName;
    public String status;
    public String pickupCode;
    public Long createdBy;
    public LocalDateTime createdAt;
    public LocalDateTime firstNotifiedAt;
    public Long archivedBy;
    public LocalDateTime archivedAt;
}
