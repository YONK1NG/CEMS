package com.cems.exception.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cems.exception.entity.ExceptionOrder;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;
@Mapper
public interface ExceptionOrderMapper extends BaseMapper<ExceptionOrder> {
    @Select("SELECT id,receive_order_id,type,status,reason,opened_by,opened_at,resolved_by,resolved_at,result_summary FROM exception_order WHERE receive_order_id=#{id} AND status IN ('OPEN','PROCESSING') ORDER BY id FOR UPDATE")
    List<ExceptionOrder> lockActive(@Param("id") long id);
    @Select("SELECT type FROM exception_order WHERE receive_order_id=#{id} AND status IN ('OPEN','PROCESSING') ORDER BY id")
    List<String> activeTypes(@Param("id") long id);
    @Update("UPDATE exception_order SET status='PROCESSING' WHERE id=#{id} AND status='OPEN'")
    int start(@Param("id") long id);
    @Update("UPDATE exception_order SET status='RESOLVED',resolved_by=#{actor},resolved_at=#{now},result_summary=#{summary} WHERE id=#{id} AND status='PROCESSING'")
    int resolve(@Param("id") long id,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("summary") String summary);
    @Insert("INSERT INTO exception_record(exception_order_id,action,actor_id,occurred_at,remark) VALUES(#{id},#{action},#{actor},#{now},#{remark})")
    int record(@Param("id") long id,@Param("action") String action,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("remark") String remark);
}
