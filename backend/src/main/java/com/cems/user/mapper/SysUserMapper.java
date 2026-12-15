package com.cems.user.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.user.entity.SysUser;
import com.cems.user.internal.UserRow;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {
    String FIELDS = "u.id, u.username, u.display_name, r.code AS role, u.enabled, u.created_at, u.updated_at";
    String JOIN = " FROM sys_user u JOIN sys_role r ON r.id = u.role_id ";
    @Select("SELECT " + FIELDS + JOIN + " WHERE u.id = #{id}")
    UserRow findProfile(@Param("id") long id);
    @Select("SELECT " + FIELDS + ", u.password_hash" + JOIN + " WHERE u.username = #{username}")
    UserRow findLogin(@Param("username") String username);
    @Select("SELECT " + FIELDS + JOIN + " WHERE u.username = #{username} AND r.code = 'STUDENT' AND u.enabled = 1")
    UserRow findEnabledStudent(@Param("username") String username);
    @Select("SELECT id, role_id, username, display_name, enabled, created_at, updated_at FROM sys_user WHERE id = #{id} FOR UPDATE")
    SysUser lockById(@Param("id") long id);
    @Update("UPDATE sys_user SET enabled = #{enabled}, updated_at = #{now} WHERE id = #{id}")
    int setEnabled(@Param("id") long id, @Param("enabled") boolean enabled, @Param("now") LocalDateTime now);
    @Select("<script> SELECT " + FIELDS + JOIN + """
            <where>
                <if test="username != null"> AND u.username = #{username} </if>
                <if test="role != null"> AND r.code = #{role} </if>
                <if test="enabled != null"> AND u.enabled = #{enabled} </if>
            </where>
            ORDER BY u.id DESC
            </script>
            """)
    IPage<UserRow> listUsers(Page<UserRow> page, @Param("username") String username,
                             @Param("role") String role, @Param("enabled") Boolean enabled);
}
