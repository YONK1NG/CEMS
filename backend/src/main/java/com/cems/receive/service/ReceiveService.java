package com.cems.receive.service;

import com.cems.common.dto.ActionDTO;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
import com.cems.receive.dto.*;
import com.cems.receive.vo.*;
import java.util.List;
public interface ReceiveService {
    PageResult<ReceiveSummaryVO> list(PageQuery page,String status,String companyId,String studentId,String trackingNo,String overdue,String from,String to);
    ReceiveDetailVO detail(long id);
    ReceiveActionVO create(ReceiveCreateDTO dto);
    ReceiveActionVO notifyOrder(long id,ActionDTO dto);
    PickupCodeVO pickupCode(long id);
    ReceiveActionVO pickup(long id,PickupDTO dto);
    ReceiveActionVO sign(long id,ActionDTO dto);
    ReceiveActionVO archive(long id,ActionDTO dto);
    List<ReceiveProgressVO> progress(long id);
}
