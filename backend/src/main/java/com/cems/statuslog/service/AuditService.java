package com.cems.statuslog.service;
import com.cems.common.enums.BusinessType;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
import com.cems.statuslog.vo.AuditLogVO;
public interface AuditService {
    PageResult<AuditLogVO> list(BusinessType type, long id, PageQuery page);
}
