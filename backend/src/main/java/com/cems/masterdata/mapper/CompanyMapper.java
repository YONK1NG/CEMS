package com.cems.masterdata.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.masterdata.entity.ExpressCompany;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface CompanyMapper extends BaseMapper<ExpressCompany> {
    @Select("SELECT id, code, name, enabled, created_at, updated_at FROM express_company WHERE id = #{id} FOR UPDATE")
    ExpressCompany lockById(@Param("id") long id);
    @Update("UPDATE express_company SET name = #{name}, updated_at = #{now} WHERE id = #{id}")
    int rename(@Param("id") long id, @Param("name") String name, @Param("now") LocalDateTime now);
    @Update("UPDATE express_company SET enabled = #{enabled}, updated_at = #{now} WHERE id = #{id}")
    int setEnabled(@Param("id") long id, @Param("enabled") boolean enabled, @Param("now") LocalDateTime now);
    @Select("""
            <script>
            SELECT id, code, name, enabled, created_at, updated_at FROM express_company
            <where>
                <if test="code != null"> AND code = #{code} </if>
                <if test="enabled != null"> AND enabled = #{enabled} </if>
            </where>
            ORDER BY id DESC
            </script>
            """)
    IPage<ExpressCompany> listMasters(Page<ExpressCompany> page, @Param("code") String code, @Param("enabled") Boolean enabled);
}
