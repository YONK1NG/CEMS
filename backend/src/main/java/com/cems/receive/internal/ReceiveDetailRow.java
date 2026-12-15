package com.cems.receive.internal;

import com.cems.receive.entity.ReceiveOrder;
import java.time.LocalDateTime;
public class ReceiveDetailRow extends ReceiveOrder {
    public Boolean companyEnabled;
    public LocalDateTime pickedUpAt;
    public LocalDateTime signedAt;
}
