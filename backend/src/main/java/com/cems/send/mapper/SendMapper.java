package com.cems.send.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.send.entity.SendOrder;
import com.cems.send.internal.*;
import org.apache.ibatis.annotations.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Mapper
public interface SendMapper extends BaseMapper<SendOrder> {
    @Select("SELECT * FROM send_order WHERE id=#{id} FOR UPDATE")
    SendOrder lockById(@Param("id") long id);
    @Select("""
        <script>
        SELECT id,student_id,company_id,company_name,status,tracking_no,created_at,dispatched_at FROM send_order
        <where>
          <if test="f.studentId != null">AND student_id=#{f.studentId}</if>
          <if test="f.companyId != null">AND company_id=#{f.companyId}</if>
          <if test="f.status != null">AND status=#{f.status}</if>
          <if test="f.trackingNo != null">AND tracking_no=#{f.trackingNo}</if>
          <if test="f.from != null">AND created_at &gt;= #{f.from} AND created_at &lt; #{f.to}</if>
        </where>
        ORDER BY created_at DESC,id DESC
        </script>
        """)
    IPage<SendOrder> list(Page<SendOrder> page,@Param("f") SendFilter f);
    @Update("UPDATE send_order SET status=#{to} WHERE id=#{id} AND status=#{from}")
    int transition(@Param("id") long id,@Param("from") String from,@Param("to") String to);
    @Update("UPDATE send_order SET status='VERIFIED',weight_kg=#{weight},fee=#{fee} WHERE id=#{id} AND status='ACCEPTED'")
    int verifyOrder(@Param("id") long id,@Param("weight") BigDecimal weight,@Param("fee") BigDecimal fee);
    @Update("UPDATE send_order SET status='COLLECTED',tracking_no=#{tracking} WHERE id=#{id} AND status='VERIFIED'")
    int collect(@Param("id") long id,@Param("tracking") String tracking);
    @Update("UPDATE send_order SET status='DISPATCHED',dispatched_at=#{now} WHERE id=#{id} AND status='COLLECTED'")
    int dispatch(@Param("id") long id,@Param("now") LocalDateTime now);
    @Insert("INSERT INTO send_record(send_order_id,action,actor_id,occurred_at,remark,physical_received,parcel_returned) VALUES(#{id},#{action},#{actor},#{now},#{remark},#{received,jdbcType=TINYINT},#{returned,jdbcType=TINYINT})")
    int record(@Param("id") long id,@Param("action") String action,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("remark") String remark,@Param("received") Boolean received,@Param("returned") Boolean returned);
    @Select("SELECT id,action,actor_id,occurred_at,remark,physical_received,parcel_returned FROM send_record WHERE send_order_id=#{id} ORDER BY occurred_at DESC,id DESC")
    IPage<SendRecordRow> records(Page<SendRecordRow> page,@Param("id") long id);
}
