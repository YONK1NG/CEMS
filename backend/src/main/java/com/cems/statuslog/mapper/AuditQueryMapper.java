package com.cems.statuslog.mapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.statuslog.internal.AuditLogRow;
import org.apache.ibatis.annotations.*;
@Mapper
public interface AuditQueryMapper {
    @Select("SELECT COUNT(*) FROM receive_order WHERE id=#{id}")
    long receiveExists(@Param("id") long id);
    @Select("SELECT id,receive_order_id AS business_id,from_status,to_status,action,actor_id,occurred_at,remark FROM receive_status_log WHERE receive_order_id=#{id} ORDER BY occurred_at ASC,id ASC")
    IPage<AuditLogRow> receiveLogs(Page<AuditLogRow> page, @Param("id") long id);
    @Select("SELECT COUNT(*) FROM send_order WHERE id=#{id}")
    long sendExists(@Param("id") long id);
    @Select("SELECT id,send_order_id AS business_id,from_status,to_status,action,actor_id,occurred_at,remark FROM send_status_log WHERE send_order_id=#{id} ORDER BY occurred_at ASC,id ASC")
    IPage<AuditLogRow> sendLogs(Page<AuditLogRow> page, @Param("id") long id);
    @Select("SELECT COUNT(*) FROM exception_order WHERE id=#{id}")
    long exceptionExists(@Param("id") long id);
    @Select("SELECT id,exception_order_id AS business_id,from_status,to_status,action,actor_id,occurred_at,remark FROM exception_status_log WHERE exception_order_id=#{id} ORDER BY occurred_at ASC,id ASC")
    IPage<AuditLogRow> exceptionLogs(Page<AuditLogRow> page, @Param("id") long id);
}
