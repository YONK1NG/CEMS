package com.cems.notification.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.notification.entity.Notification;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
    @Select("""
        <script>SELECT id,receive_order_id,recipient_id,kind,title,content,created_by,created_at,read_at FROM notification WHERE recipient_id=#{owner}
        <if test="unread != null and unread">AND read_at IS NULL</if>
        <if test="unread != null and !unread">AND read_at IS NOT NULL</if>
        ORDER BY created_at DESC,id DESC</script>
        """)
    IPage<Notification> list(Page<Notification> page,@Param("owner") long owner,@Param("unread") Boolean unread);
    @Select("SELECT id,receive_order_id,recipient_id,kind,title,content,created_by,created_at,read_at FROM notification WHERE id=#{id} AND recipient_id=#{owner} FOR UPDATE")
    Notification lockOwned(@Param("id") long id,@Param("owner") long owner);
    @Update("UPDATE notification SET read_at=#{now} WHERE id=#{id} AND recipient_id=#{owner} AND read_at IS NULL")
    int markRead(@Param("id") long id,@Param("owner") long owner,@Param("now") LocalDateTime now);
}
