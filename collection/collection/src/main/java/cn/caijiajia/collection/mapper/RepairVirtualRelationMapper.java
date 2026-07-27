package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.RepairVirtualRelation;
import org.apache.ibatis.annotations.*;

public interface RepairVirtualRelationMapper {
    @Delete({
        "delete from repair_virtual_relation",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int deleteByPrimaryKey(Long id);

    @Insert({
        "insert into repair_virtual_relation (batch_detail_id, virtual_id, ",
        "unicom_custom_id, bind_id, ",
        "bind_time, created_at, ",
        "created_by, updated_at, ",
        "updated_by)",
        "values (#{batchDetailId,jdbcType=BIGINT}, #{virtualId,jdbcType=BIGINT}, ",
        "#{unicomCustomId,jdbcType=VARCHAR}, #{bindId,jdbcType=VARCHAR}, ",
        "#{bindTime,jdbcType=TIMESTAMP}, #{createdAt,jdbcType=TIMESTAMP}, ",
        "#{createdBy,jdbcType=VARCHAR}, #{updatedAt,jdbcType=TIMESTAMP}, ",
        "#{updatedBy,jdbcType=VARCHAR})"
    })
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="id", before=false, resultType=Long.class)
    int insert(RepairVirtualRelation record);

    int insertSelective(RepairVirtualRelation record);

    @Select({
        "select",
        "id, batch_detail_id, virtual_id, unicom_custom_id, bind_id, bind_time, created_at, ",
        "created_by, updated_at, updated_by",
        "from repair_virtual_relation",
        "where id = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("BaseResultMap")
    RepairVirtualRelation selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RepairVirtualRelation record);

    @Update({
        "update repair_virtual_relation",
        "set batch_detail_id = #{batchDetailId,jdbcType=BIGINT},",
          "virtual_id = #{virtualId,jdbcType=BIGINT},",
          "unicom_custom_id = #{unicomCustomId,jdbcType=VARCHAR},",
          "bind_id = #{bindId,jdbcType=VARCHAR},",
          "bind_time = #{bindTime,jdbcType=TIMESTAMP},",
          "created_at = #{createdAt,jdbcType=TIMESTAMP},",
          "created_by = #{createdBy,jdbcType=VARCHAR},",
          "updated_at = #{updatedAt,jdbcType=TIMESTAMP},",
          "updated_by = #{updatedBy,jdbcType=VARCHAR}",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(RepairVirtualRelation record);

    int deleteFromHour(@Param("hourUnit") int hourUnit);

    @Select({
            "select *",
            "from repair_virtual_relation",
            "where virtual_id = #{virtualId}"
    })
    @ResultMap("BaseResultMap")
    RepairVirtualRelation selectByVirtualId(@Param("virtualId") String virtualId);

    @Select({
            "select *",
            "from repair_virtual_relation",
            "where batch_detail_id = #{batchId}"
    })
    @ResultMap("BaseResultMap")
    RepairVirtualRelation selectByBatchId(@Param("batchId") String batchId);


    @Select({
            "select count(1) from repair_virtual_relation",
            "where batch_detail_id=#{batchDetailId}"
    })
    int selectByDetailId(@Param("batchDetailId") long batchDetailId);
}