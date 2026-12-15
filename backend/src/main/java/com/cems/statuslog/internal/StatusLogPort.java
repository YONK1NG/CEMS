package com.cems.statuslog.internal;

import com.cems.common.enums.*;
import java.time.LocalDateTime;
public interface StatusLogPort {
    void appendReceive(long id,ReceiveStatus from,ReceiveStatus to,ReceiveAction action,long actor,LocalDateTime now,String remark);
    void appendSend(long id,SendStatus from,SendStatus to,SendAction action,long actor,LocalDateTime now,String remark);
    void appendException(long id,ExceptionStatus from,ExceptionStatus to,ExceptionAction action,long actor,LocalDateTime now,String remark);
}
