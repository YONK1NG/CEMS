package com.cems.masterdata.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.cems.masterdata.entity.Shelf;
import org.apache.ibatis.annotations.*;
import java.time.LocalDateTime;
@Mapper
public interface ShelfMapper extends BaseMapper<Shelf> {
    @Select("SELECT id, code, name, enabled, created_at, updated_at FROM shelf WHERE id = #{id} FOR UPDATE")
    Shelf lockById(@Param("id") long id);
    @Update("UPDATE shelf SET name = #{name}, updated_at = #{now} WHERE id = #{id}")
    int rename(@Param("id") long id, @Param("name") String name, @Param("now") LocalDateTime now);
    @Update("UPDATE shelf SET enabled = #{enabled}, updated_at = #{now} WHERE id = #{id}")
    int setEnabled(@Param("id") long id, @Param("enabled") boolean enabled, @Param("now") LocalDateTime now);
    @Select("""
            <script>
            SELECT id, code, name, enabled, created_at, updated_at FROM shelf
            <where>
                <if test="code != null"> AND code = #{code} </if>
                <if test="enabled != null"> AND enabled = #{enabled} </if>
            </where>
            ORDER BY id DESC
            </script>
            """)
    IPage<Shelf> listMasters(Page<Shelf> page, @Param("code") String code, @Param("enabled") Boolean enabled);
}
