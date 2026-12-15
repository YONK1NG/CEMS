package com.cems.receive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cems.receive.entity.PickupAttempt;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface PickupAttemptMapper extends BaseMapper<PickupAttempt> {
    @Select("SELECT * FROM pickup_attempt WHERE receive_order_id=#{id} AND staff_id=#{staff} FOR UPDATE")
    PickupAttempt lock(@Param("id") long id,@Param("staff") long staff);
    @Update("UPDATE pickup_attempt SET failed_count=#{count},last_failed_at=#{last},locked_until=#{until},updated_at=#{now} WHERE id=#{id}")
    int updateAttempt(@Param("id") long id,@Param("count") int count,@Param("last") LocalDateTime last,@Param("until") LocalDateTime until,@Param("now") LocalDateTime now);
}
