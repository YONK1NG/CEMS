package com.cems.exception.service;
import com.cems.common.dto.ActionDTO;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
import com.cems.exception.dto.*;
import com.cems.exception.vo.*;
import java.util.List;
public interface ExceptionService {
    PageResult<ExceptionVO> list(PageQuery page,String receiveOrderId,String type,String status,String studentId,String from,String to);
    ExceptionVO detail(long id);
    ExceptionActionVO create(ExceptionCreateDTO dto);
    ExceptionActionVO start(long id,ActionDTO dto);
    ExceptionActionVO remind(long id,ActionDTO dto);
    ExceptionActionVO resolveAddress(long id,AddressResolveDTO dto);
    PageResult<ExceptionRecordVO> records(long id,PageQuery page);
    List<ExceptionProgressVO> progress(long id);
}
