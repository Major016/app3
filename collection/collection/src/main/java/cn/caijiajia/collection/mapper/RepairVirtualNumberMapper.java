package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.RepairVirtualNumber;
import cn.caijiajia.collection.form.req.RepairVirtualListReq;
import cn.caijiajia.collection.form.resp.RepairVirtualListResp;
import com.github.pagehelper.PageInfo;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface RepairVirtualNumberMapper {
    @Insert({
        "insert into repair_virtual_number (user_name, custom_name, ",
        "virtual_no, show_no, ",
        "created_at, created_by, ",
        "updated_at, updated_by)",
        "values (#{userName,jdbcType=VARCHAR}, #{customName,jdbcType=VARCHAR}, ",
        "#{virtualNo,jdbcType=VARCHAR}, #{showNo,jdbcType=VARCHAR}, ",
        "#{createdAt,jdbcType=TIMESTAMP}, #{createdBy,jdbcType=VARCHAR}, ",
        "#{updatedAt,jdbcType=TIMESTAMP}, #{updatedBy,jdbcType=VARCHAR})"
    })
    int insert(RepairVirtualNumber record);

    @Delete({
            "delete from repair_virtual_number where id=#{id} "
    })
    int delete(@Param("id") String id);

    int insertSelective(RepairVirtualNumber record);

    @Select({
        "select",
        "id, user_name, custom_name, virtual_no, show_no, created_at, created_by, updated_at, ",
        "updated_by",
        "from repair_virtual_number",
        "where id = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    RepairVirtualNumber selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RepairVirtualNumber record);

    @Update({
        "update repair_virtual_number",
        "set user_name = #{userName,jdbcType=VARCHAR},",
          "custom_name = #{customName,jdbcType=VARCHAR},",
          "virtual_no = #{virtualNo,jdbcType=VARCHAR},",
          "show_no = #{showNo,jdbcType=VARCHAR},",
          "created_at = #{createdAt,jdbcType=TIMESTAMP},",
          "created_by = #{createdBy,jdbcType=VARCHAR},",
          "updated_at = #{updatedAt,jdbcType=TIMESTAMP},",
          "updated_by = #{updatedBy,jdbcType=VARCHAR}",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(RepairVirtualNumber record);


    List<RepairVirtualListResp> list(@Param("param") RepairVirtualListReq listReq);

    @Select({
            "select id, user_name, custom_name, virtual_no, show_no, created_at, created_by, updated_at,updated_by",
            "from repair_virtual_number",
            "where user_name = #{userName} order by id desc limit 1"
    })
    @ResultMap("BaseResultMap")
    RepairVirtualNumber selectByUserName(@Param("userName") String userName);


    @Select({
            "<script>",
            "select count(1)",
            "from repair_virtual_number",
            "where user_name = #{userName}",
            "<if test='id != null'>",
            " and id!=#{id}",
            "</if>",
            "</script>"
    })
    int selectCountByUserName(@Param("userName") String userName,@Param("id") Long id);

    @Select({
            "<script>",
            "select count(1)  from repair_virtual_number ",
            "where virtual_no = #{virtualNo} and show_no=#{showNo}",
            "<if test='id != null'>",
            " and id!=#{id}",
            "</if>",
            "</script>"
    })
    int selectCountByPhone(@Param("virtualNo") String virtualNo,@Param("showNo")String showNo,@Param("id") Long id);

}