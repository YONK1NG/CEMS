package com.cems.send.service;
import com.cems.common.dto.ActionDTO;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
import com.cems.send.dto.*;
import com.cems.send.vo.*;
import java.util.List;
public interface SendService {
    PageResult<SendSummaryVO> list(PageQuery page,String status,String companyId,String studentId,String trackingNo,String from,String to);
    SendDetailVO detail(long id);
    SendActionVO create(SendCreateDTO dto);
    SendActionVO accept(long id,ActionDTO dto);
    SendActionVO verifyOrder(long id,SendVerifyDTO dto);
    SendActionVO collect(long id,SendCollectDTO dto);
    SendActionVO dispatch(long id,ActionDTO dto);
    SendActionVO cancel(long id,ReasonDTO dto);
    SendActionVO reject(long id,SendRejectDTO dto);
    List<SendProgressVO> progress(long id);
    PageResult<SendRecordVO> records(long id,PageQuery page);
}
