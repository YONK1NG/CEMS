package com.cems.statuslog.mapper;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
import java.util.List;
import com.cems.statuslog.internal.ProgressRow;
@Mapper
public interface StatusLogMapper {
    @Insert("INSERT INTO receive_status_log(receive_order_id,from_status,to_status,action,actor_id,occurred_at,remark) VALUES(#{id},#{from},#{to},#{action},#{actor},#{now},#{remark})")
    int appendReceive(@Param("id") long id,@Param("from") String from,@Param("to") String to,@Param("action") String action,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("remark") String remark);
    @Select("SELECT to_status AS status,occurred_at FROM receive_status_log WHERE receive_order_id=#{id} ORDER BY occurred_at,id")
    List<ProgressRow> receiveProgress(@Param("id") long id);
    @Insert("INSERT INTO send_status_log(send_order_id,from_status,to_status,action,actor_id,occurred_at,remark) VALUES(#{id},#{from},#{to},#{action},#{actor},#{now},#{remark})")
    int appendSend(@Param("id") long id,@Param("from") String from,@Param("to") String to,@Param("action") String action,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("remark") String remark);
    @Select("SELECT to_status AS status,occurred_at FROM send_status_log WHERE send_order_id=#{id} ORDER BY occurred_at,id")
    List<ProgressRow> sendProgress(@Param("id") long id);
    @Insert("INSERT INTO exception_status_log(exception_order_id,from_status,to_status,action,actor_id,occurred_at,remark) VALUES(#{id},#{from},#{to},#{action},#{actor},#{now},#{remark})")
    int appendException(@Param("id") long id,@Param("from") String from,@Param("to") String to,@Param("action") String action,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("remark") String remark);
    @Select("SELECT to_status AS status,occurred_at FROM exception_status_log WHERE exception_order_id=#{id} ORDER BY occurred_at,id")
    List<ProgressRow> exceptionProgress(@Param("id") long id);
}
