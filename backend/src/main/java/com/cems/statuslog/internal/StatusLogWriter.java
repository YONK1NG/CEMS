package com.cems.statuslog.internal;
import com.cems.common.enums.*;
import com.cems.statuslog.mapper.StatusLogMapper;
import com.cems.common.validation.BusinessInputs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.LocalDateTime;
@Service
@Transactional(propagation=Propagation.MANDATORY)
public class StatusLogWriter implements StatusLogPort {
    private final StatusLogMapper mapper;
    public StatusLogWriter(StatusLogMapper mapper){this.mapper=mapper;}
    @Override public void appendReceive(long id,ReceiveStatus from,ReceiveStatus to,ReceiveAction action,long actor,LocalDateTime now,String remark) {
        BusinessInputs.changed(mapper.appendReceive(id,from==null?null:from.name(),to.name(),action.name(),actor,now,remark));
    }
    @Override public void appendSend(long id,SendStatus from,SendStatus to,SendAction action,long actor,LocalDateTime now,String remark) {
        BusinessInputs.changed(mapper.appendSend(id,from==null?null:from.name(),to.name(),action.name(),actor,now,remark));
    }
    @Override public void appendException(long id,ExceptionStatus from,ExceptionStatus to,ExceptionAction action,long actor,LocalDateTime now,String remark) {
        BusinessInputs.changed(mapper.appendException(id,from==null?null:from.name(),to.name(),action.name(),actor,now,remark));
    }
}
