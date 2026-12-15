package com.cems.masterdata.vo;
import com.cems.common.time.BusinessClock;
import com.cems.common.validation.IdCodec;
import java.time.LocalDateTime;
public record MasterVO(String id, String code, String name, boolean enabled, String createdAt, String updatedAt) {
    public static MasterVO from(long id, String code, String name, boolean enabled, LocalDateTime createdAt, LocalDateTime updatedAt) {
        return new MasterVO(IdCodec.formatId(id), code, name, enabled, BusinessClock.toApiTime(createdAt), BusinessClock.toApiTime(updatedAt));
    }
}
