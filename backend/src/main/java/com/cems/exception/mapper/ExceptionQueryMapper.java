package com.cems.exception.mapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.exception.entity.ExceptionOrder;
import com.cems.exception.internal.*;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface ExceptionQueryMapper {
    @Select("""
        <script>
        SELECT e.id,e.receive_order_id,e.type,e.status,e.opened_at,e.resolved_at,e.result_summary
        FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id
        <where>
          <if test="f.receiveOrderId != null">AND e.receive_order_id=#{f.receiveOrderId}</if>
          <if test="f.studentId != null">AND r.student_id=#{f.studentId}</if>
          <if test="f.type != null">AND e.type=#{f.type}</if>
          <if test="f.status != null">AND e.status=#{f.status}</if>
          <if test="f.from != null">AND e.opened_at &gt;= #{f.from} AND e.opened_at &lt; #{f.to}</if>
        </where>
        ORDER BY e.opened_at DESC,e.id DESC
        </script>
        """)
    IPage<ExceptionOrder> list(Page<ExceptionOrder> page,@Param("f") ExceptionFilter f);
    @Select("""
        <script>
        SELECT e.id,e.receive_order_id,e.type,e.status,e.opened_at,e.resolved_at,e.result_summary
        FROM exception_order e JOIN receive_order r ON r.id=e.receive_order_id
        WHERE e.id=#{id}
        <if test="student != null">AND r.student_id=#{student}</if>
        </script>
        """)
    ExceptionOrder visible(@Param("id") long id,@Param("student") Long student);
    @Select("SELECT receive_order_id FROM exception_order WHERE id=#{id}")
    Long parentId(@Param("id") long id);
    @Select("SELECT id,action,actor_id,occurred_at,remark,old_address,new_address,notification_id FROM exception_record WHERE exception_order_id=#{id} ORDER BY occurred_at DESC,id DESC")
    IPage<ExceptionRecordRow> records(Page<ExceptionRecordRow> page,@Param("id") long id);
    // Compare the locked row's current address using the same collation as the schema CHECK.
    @Select("SELECT CONVERT(#{oldAddress} USING utf8mb4) COLLATE utf8mb4_0900_ai_ci <> CONVERT(#{newAddress} USING utf8mb4) COLLATE utf8mb4_0900_ai_ci")
    boolean addressDiffers(@Param("oldAddress") String oldAddress,@Param("newAddress") String newAddress);
    @Insert("INSERT INTO exception_record(exception_order_id,action,actor_id,occurred_at,remark,old_address,new_address,notification_id) VALUES(#{id},#{action},#{actor},#{now},#{remark},#{oldAddress},#{newAddress},#{notificationId})")
    int linkedRecord(@Param("id") long id,@Param("action") String action,@Param("actor") long actor,@Param("now") LocalDateTime now,@Param("remark") String remark,@Param("oldAddress") String oldAddress,@Param("newAddress") String newAddress,@Param("notificationId") Long notificationId);
}
