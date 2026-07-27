package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.RepairBatch;
import cn.caijiajia.collection.form.req.RepairBatchListReq;
import cn.caijiajia.collection.form.resp.RepairBatchListResp;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface RepairBatchMapper {
    @Insert({
        "insert into repair_batch (batch_no, upload_num, ",
        "repair_num, upload_type, ",
        "repair_status, repair_time, ",
        "created_at, created_by, ",
        "updated_at, updated_by, ",
        "resp_content)",
        "values (#{batchNo,jdbcType=VARCHAR}, #{uploadNum,jdbcType=INTEGER}, ",
        "#{repairNum,jdbcType=INTEGER}, #{uploadType,jdbcType=VARCHAR}, ",
        "#{repairStatus,jdbcType=VARCHAR}, #{repairTime,jdbcType=TIMESTAMP}, ",
        "#{createdAt,jdbcType=TIMESTAMP}, #{createdBy,jdbcType=VARCHAR}, ",
        "#{updatedAt,jdbcType=TIMESTAMP}, #{updatedBy,jdbcType=VARCHAR}, ",
        "#{respContent,jdbcType=LONGVARCHAR})"
    })
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="id", before=false, resultType=Long.class)
    int insert(RepairBatch record);

    int insertSelective(RepairBatch record);

    @Select({
        "select",
        "id, batch_no, upload_num, repair_num, upload_type, repair_status, repair_time, ",
        "created_at, created_by, updated_at, updated_by, resp_content",
        "from repair_batch",
        "where id = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("ResultMapWithBLOBs")
    RepairBatch selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RepairBatch record);

    @Update({
        "update repair_batch",
        "set batch_no = #{batchNo,jdbcType=VARCHAR},",
          "upload_num = #{uploadNum,jdbcType=INTEGER},",
          "repair_num = #{repairNum,jdbcType=INTEGER},",
          "upload_type = #{uploadType,jdbcType=VARCHAR},",
          "repair_status = #{repairStatus,jdbcType=VARCHAR},",
          "repair_time = #{repairTime,jdbcType=TIMESTAMP},",
          "created_at = #{createdAt,jdbcType=TIMESTAMP},",
          "created_by = #{createdBy,jdbcType=VARCHAR},",
          "updated_at = #{updatedAt,jdbcType=TIMESTAMP},",
          "updated_by = #{updatedBy,jdbcType=VARCHAR},",
          "resp_content = #{respContent,jdbcType=LONGVARCHAR}",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKeyWithBLOBs(RepairBatch record);

    @Update({
        "update repair_batch",
        "set batch_no = #{batchNo,jdbcType=VARCHAR},",
          "upload_num = #{uploadNum,jdbcType=INTEGER},",
          "repair_num = #{repairNum,jdbcType=INTEGER},",
          "upload_type = #{uploadType,jdbcType=VARCHAR},",
          "repair_status = #{repairStatus,jdbcType=VARCHAR},",
          "repair_time = #{repairTime,jdbcType=TIMESTAMP},",
          "created_at = #{createdAt,jdbcType=TIMESTAMP},",
          "created_by = #{createdBy,jdbcType=VARCHAR},",
          "updated_at = #{updatedAt,jdbcType=TIMESTAMP},",
          "updated_by = #{updatedBy,jdbcType=VARCHAR}",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(RepairBatch record);

    List<RepairBatchListResp> list(@Param("param") RepairBatchListReq batchListReq);

    int repairBatchBack(@Param("dayUnit") int dayUnit);

    @Select({
            "select *",
            "from repair_batch ",
            "where  repair_status in('PENDING','PROCESS')  order by id limit ${limit}"
    })
    @ResultMap("BaseResultMap")
    List<RepairBatch> selectPendingBatch(@Param("limit") int limit);
}