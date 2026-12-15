package com.cems.receive.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.receive.entity.ReceiveOrder;
import com.cems.receive.internal.*;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface ReceiveMapper extends BaseMapper<ReceiveOrder> {
    @Select("SELECT * FROM receive_order WHERE id=#{id} FOR UPDATE")
    ReceiveOrder lockById(@Param("id") long id);
    @Select("SELECT r.*,c.enabled AS company_enabled,p.picked_up_at,p.signed_at FROM receive_order r JOIN express_company c ON c.id=r.company_id LEFT JOIN pickup_record p ON p.receive_order_id=r.id WHERE r.id=#{id}")
    ReceiveDetailRow detail(@Param("id") long id);
    @Select("""
        <script>
        SELECT id,company_id,company_name,tracking_no,student_id,student_name,shelf_id,shelf_code,shelf_name,status,created_at,first_notified_at
        FROM receive_order
        <where>
          <if test="f.studentId != null">AND student_id=#{f.studentId}</if>
          <if test="f.companyId != null">AND company_id=#{f.companyId}</if>
          <if test="f.status != null">AND status=#{f.status}</if>
          <if test="f.trackingNo != null">AND tracking_no=#{f.trackingNo}</if>
          <if test="f.overdue != null and f.overdue">AND status='NOTIFIED' AND first_notified_at &lt;= #{f.cutoff}</if>
          <if test="f.overdue != null and !f.overdue">AND (status&lt;&gt;'NOTIFIED' OR first_notified_at &gt; #{f.cutoff})</if>
          <if test="f.from != null">AND created_at &gt;= #{f.from} AND created_at &lt; #{f.to}</if>
        </where>
        ORDER BY created_at DESC,id DESC
        </script>
        """)
    IPage<ReceiveOrder> list(Page<ReceiveOrder> page,@Param("f") ReceiveFilter f);
    @Update("UPDATE receive_order SET status='NOTIFIED',first_notified_at=#{now} WHERE id=#{id} AND status='IN_STOCK' AND first_notified_at IS NULL")
    int notifyOrder(@Param("id") long id,@Param("now") LocalDateTime now);
    @Update("UPDATE receive_order SET status='PICKED_UP',pickup_code=NULL WHERE id=#{id} AND status='NOTIFIED'")
    int pickup(@Param("id") long id);
    @Update("UPDATE receive_order SET status='SIGNED' WHERE id=#{id} AND status='PICKED_UP'")
    int sign(@Param("id") long id);
    @Update("UPDATE receive_order SET status='ARCHIVED',archived_by=#{actor},archived_at=#{now} WHERE id=#{id} AND status='SIGNED'")
    int archive(@Param("id") long id,@Param("actor") long actor,@Param("now") LocalDateTime now);
    @Update("UPDATE receive_order SET address=#{address} WHERE id=#{id} AND status IN ('IN_STOCK','NOTIFIED')")
    int updateAddress(@Param("id") long id,@Param("address") String address);
    @Insert("INSERT INTO pickup_record(receive_order_id,picked_up_by,picked_up_at) VALUES(#{id},#{actor},#{now})")
    int insertPickup(@Param("id") long id,@Param("actor") long actor,@Param("now") LocalDateTime now);
    @Update("UPDATE pickup_record SET signed_by=#{actor},signed_at=#{now} WHERE receive_order_id=#{id} AND signed_at IS NULL")
    int signPickup(@Param("id") long id,@Param("actor") long actor,@Param("now") LocalDateTime now);
}
