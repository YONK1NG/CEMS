package com.cems.exception.internal;

import com.cems.exception.entity.ExceptionOrder;
import com.cems.exception.mapper.ExceptionOrderMapper;
import com.cems.statuslog.internal.StatusLogPort;
import com.cems.common.enums.*;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.validation.BusinessInputs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.util.List;
import java.time.LocalDateTime;
@Service
@Transactional(propagation=Propagation.MANDATORY)
public class ExceptionParticipant {
    private final ExceptionOrderMapper mapper;
    private final StatusLogPort logs;
    public ExceptionParticipant(ExceptionOrderMapper mapper,StatusLogPort logs){this.mapper=mapper;this.logs=logs;}
    // Must be called after locking parent receive_order.
    public List<ExceptionOrder> lockByReceive(long id){return mapper.lockActive(id);}
    public boolean hasAddressError(List<ExceptionOrder> rows){return rows.stream().anyMatch(r->"ADDRESS_ERROR".equals(r.type));}
    public void requireNoAddressError(List<ExceptionOrder> rows){if(hasAddressError(rows)) throw new BusinessException(ErrorCode.ADDRESS_ERROR_BLOCKED);}
    public void resolveOverdueAfterPickup(List<ExceptionOrder> rows,long actor,LocalDateTime now){
        for(var r:rows){
            if(!"OVERDUE".equals(r.type)) continue;
            boolean open="OPEN".equals(r.status);
            String summary="已完成取件，超期异常已结案";
            if(open){
                BusinessInputs.changed(mapper.start(r.id));
                BusinessInputs.changed(mapper.record(r.id,"AUTO_START",actor,now,"取件联动自动开始处理"));
            }
            BusinessInputs.changed(mapper.resolve(r.id,actor,now,summary));
            BusinessInputs.changed(mapper.record(r.id,"AUTO_RESOLVE",actor,now,summary));
            if(open) logs.appendException(r.id,ExceptionStatus.OPEN,ExceptionStatus.PROCESSING,ExceptionAction.AUTO_START,actor,now,"取件联动自动开始处理");
            logs.appendException(r.id,ExceptionStatus.PROCESSING,ExceptionStatus.RESOLVED,ExceptionAction.AUTO_RESOLVE,actor,now,summary);
        }
    }
}
