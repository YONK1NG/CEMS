package com.cems.masterdata.service;
import com.cems.common.result.PageResult;
import com.cems.common.validation.PageQuery;
import com.cems.masterdata.dto.*;
import com.cems.masterdata.vo.MasterVO;
public interface CompanyService {
    PageResult<MasterVO> list(PageQuery page, String code, Boolean enabled);
    MasterVO create(MasterCreateDTO dto);
    MasterVO rename(long id, MasterUpdateDTO dto);
    MasterVO setEnabled(long id, boolean enabled);
}
