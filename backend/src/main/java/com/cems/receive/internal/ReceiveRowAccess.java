package com.cems.receive.internal;

import com.cems.receive.entity.ReceiveOrder;
import com.cems.receive.mapper.ReceiveMapper;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.common.validation.BusinessInputs;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
@Transactional(propagation=Propagation.MANDATORY)
public class ReceiveRowAccess {
    private final ReceiveMapper mapper;
    public ReceiveRowAccess(ReceiveMapper mapper){this.mapper=mapper;}
    public ReceiveOrder lockById(long id){
        ReceiveOrder row=mapper.lockById(id); if(row==null) throw new BusinessException(ErrorCode.NOT_FOUND); return row;
    }
    // Caller must hold the receive row lock and validate address exception and state.
    public void updateAddress(long id,String address){BusinessInputs.changed(mapper.updateAddress(id,BusinessInputs.text(address,255)));}
}
