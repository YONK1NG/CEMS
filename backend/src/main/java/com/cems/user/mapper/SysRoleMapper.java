package com.cems.user.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cems.user.entity.SysRole;
import org.apache.ibatis.annotations.*;
@Mapper
public interface SysRoleMapper extends BaseMapper<SysRole> {
    @Select("SELECT id FROM sys_role WHERE code = #{code}")
    Long findId(@Param("code") String code);
}
