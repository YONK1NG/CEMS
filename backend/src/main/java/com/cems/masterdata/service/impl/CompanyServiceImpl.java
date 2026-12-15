package com.cems.masterdata.service.impl;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.cems.common.enums.UserRole;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.*;
import com.cems.common.security.UserContext;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.PageQuery;
import com.cems.masterdata.dto.*;
import com.cems.masterdata.entity.ExpressCompany;
import com.cems.masterdata.internal.MasterInputs;
import com.cems.masterdata.mapper.CompanyMapper;
import com.cems.masterdata.service.CompanyService;
import com.cems.masterdata.vo.MasterVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import java.time.LocalDateTime;
@Service
public class CompanyServiceImpl implements CompanyService {
    private final CompanyMapper mapper;
    private final BusinessClock clock;
    public CompanyServiceImpl(CompanyMapper mapper, BusinessClock clock) { this.mapper = mapper; this.clock = clock; }
    @Override @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public PageResult<MasterVO> list(PageQuery page, String code, Boolean enabled) {
        var user = UserContext.requireRole(UserRole.STUDENT, UserRole.STAFF, UserRole.ADMIN);
        Boolean filter = MasterInputs.effectiveEnabled(user.role(), enabled);
        IPage<ExpressCompany> result = mapper.listMasters(page.<ExpressCompany>toPage(), code == null ? null : MasterInputs.code(code), filter);
        return new PageResult<>(result.getRecords().stream().map(CompanyServiceImpl::toVO).toList(), result.getTotal(), page.page(), page.size());
    }
    @Override @Transactional
    public MasterVO create(MasterCreateDTO dto) {
        UserContext.requireRole(UserRole.ADMIN);
        ExpressCompany row = new ExpressCompany();
        row.code = MasterInputs.code(dto.code());
        row.name = MasterInputs.name(dto.name());
        row.enabled = true;
        row.createdAt = row.updatedAt = clock.now();
        try {
            if (mapper.insert(row) != 1 || row.id == null) throw new IllegalStateException("Master insert failed");
        } catch (DuplicateKeyException ex) { throw new BusinessException(ErrorCode.DUPLICATE_IDENTIFIER); }
        return toVO(row);
    }
    @Override @Transactional
    public MasterVO rename(long id, MasterUpdateDTO dto) {
        UserContext.requireRole(UserRole.ADMIN);
        String name = MasterInputs.name(dto.name());
        ExpressCompany row = lock(id);
        if (!name.equals(row.name)) {
            var now = updateTime(row.updatedAt);
            if (mapper.rename(id, name, now) != 1) throw new IllegalStateException("Master rename failed");
            row.name = name;
            row.updatedAt = now;
        }
        return toVO(row);
    }
    @Override @Transactional
    public MasterVO setEnabled(long id, boolean enabled) {
        UserContext.requireRole(UserRole.ADMIN);
        ExpressCompany row = lock(id);
        if (Boolean.TRUE.equals(row.enabled) != enabled) {
            var now = updateTime(row.updatedAt);
            if (mapper.setEnabled(id, enabled, now) != 1) throw new IllegalStateException("Master status update failed");
            row.enabled = enabled;
            row.updatedAt = now;
        }
        return toVO(row);
    }
    private ExpressCompany lock(long id) {
        ExpressCompany row = mapper.lockById(id);
        if (row == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        return row;
    }
    private LocalDateTime updateTime(LocalDateTime previous) {
        LocalDateTime now = clock.now();
        return now.isBefore(previous) ? previous : now;
    }
    private static MasterVO toVO(ExpressCompany row) {
        return MasterVO.from(row.id, row.code, row.name, Boolean.TRUE.equals(row.enabled), row.createdAt, row.updatedAt);
    }
}
