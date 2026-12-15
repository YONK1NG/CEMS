package com.cems.masterdata.internal;
import com.cems.common.exception.BusinessException;
import com.cems.common.result.ErrorCode;
import com.cems.masterdata.entity.Shelf;
import com.cems.masterdata.mapper.ShelfMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
@Service
public class ShelfAccessImpl implements ShelfAccess {
    private final ShelfMapper mapper;
    public ShelfAccessImpl(ShelfMapper mapper) { this.mapper = mapper; }
    @Override @Transactional(propagation = Propagation.MANDATORY)
    public ShelfRef lockEnabledShelf(long id) {
        Shelf row = mapper.lockById(id);
        if (row == null) throw new BusinessException(ErrorCode.NOT_FOUND);
        if (!Boolean.TRUE.equals(row.enabled)) throw new BusinessException(ErrorCode.REFERENCE_DISABLED);
        return new ShelfRef(row.id, row.code, row.name);
    }
}
