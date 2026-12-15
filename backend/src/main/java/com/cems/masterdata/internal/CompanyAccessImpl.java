package com.cems.masterdata.internal;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.masterdata.entity.ExpressCompany;
import com.cems.masterdata.mapper.CompanyMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class CompanyAccessImpl implements CompanyAccess {
    private final CompanyMapper mapper;
    public CompanyAccessImpl(CompanyMapper mapper) { this.mapper = mapper; }
    @Override @Transactional(propagation = Propagation.MANDATORY)
    public CompanyRef lockEnabledCompany(long id) {
        ExpressCompany row = mapper.lockById(id);
        if (row == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        if (!Boolean.TRUE.equals(row.enabled)) throw new BusinessException(ErrorCode.REFERENCE_DISABLED);
        return new CompanyRef(row.id, row.code, row.name);
    }
}
