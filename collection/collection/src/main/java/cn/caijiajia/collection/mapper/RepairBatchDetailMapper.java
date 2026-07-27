package cn.caijiajia.collection.mapper;

import cn.caijiajia.collection.domain.RepairBatchDetail;
import cn.caijiajia.collection.form.req.BatchDetailListReq;
import cn.caijiajia.collection.form.resp.BatchDetailListResp;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface RepairBatchDetailMapper {
    @Insert({
        "insert into repair_batch_detail (batch_no, case_no, ",
        "custom_no, uid, mobile, ",
        "phone_num, idno, ",
        "idno_md5, custom_name, ",
        "repair_status, created_at, ",
        "created_by, updated_at, ",
        "updated_by, unicom_customer_ids)",
        "values (#{batchNo,jdbcType=VARCHAR}, #{caseNo,jdbcType=VARCHAR}, ",
        "#{customNo,jdbcType=VARCHAR}, #{uid,jdbcType=VARCHAR}, #{mobile,jdbcType=VARCHAR}, ",
        "#{phoneNum,jdbcType=INTEGER}, #{idno,jdbcType=VARCHAR}, ",
        "#{idnoMd5,jdbcType=VARCHAR}, #{customName,jdbcType=VARCHAR}, ",
        "#{repairStatus,jdbcType=VARCHAR}, #{createdAt,jdbcType=TIMESTAMP}, ",
        "#{createdBy,jdbcType=VARCHAR}, #{updatedAt,jdbcType=TIMESTAMP}, ",
        "#{updatedBy,jdbcType=VARCHAR}, #{unicomCustomerIds,jdbcType=LONGVARCHAR})"
    })
    @SelectKey(statement="SELECT LAST_INSERT_ID()", keyProperty="id", before=false, resultType=Long.class)
    int insert(RepairBatchDetail record);

    int insertSelective(RepairBatchDetail record);

    @Select({
        "select",
        "id, batch_no, case_no, custom_no, uid, mobile, phone_num, idno, idno_md5, custom_name, ",
        "repair_status, created_at, created_by, updated_at, updated_by, unicom_customer_ids",
        "from repair_batch_detail",
        "where id = #{id,jdbcType=BIGINT}"
    })
    @ResultMap("ResultMapWithBLOBs")
    RepairBatchDetail selectByPrimaryKey(Long id);

    int updateByPrimaryKeySelective(RepairBatchDetail record);

    @Update({
        "update repair_batch_detail",
        "set batch_no = #{batchNo,jdbcType=VARCHAR},",
          "case_no = #{caseNo,jdbcType=VARCHAR},",
          "custom_no = #{customNo,jdbcType=VARCHAR},",
          "uid = #{uid,jdbcType=VARCHAR},",
          "mobile = #{mobile,jdbcType=VARCHAR},",
          "phone_num = #{phoneNum,jdbcType=INTEGER},",
          "idno = #{idno,jdbcType=VARCHAR},",
          "idno_md5 = #{idnoMd5,jdbcType=VARCHAR},",
          "custom_name = #{customName,jdbcType=VARCHAR},",
          "repair_status = #{repairStatus,jdbcType=VARCHAR},",
          "created_at = #{createdAt,jdbcType=TIMESTAMP},",
          "created_by = #{createdBy,jdbcType=VARCHAR},",
          "updated_at = #{updatedAt,jdbcType=TIMESTAMP},",
          "updated_by = #{updatedBy,jdbcType=VARCHAR},",
          "unicom_customer_ids = #{unicomCustomerIds,jdbcType=LONGVARCHAR}",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKeyWithBLOBs(RepairBatchDetail record);

    @Update({
        "update repair_batch_detail",
        "set batch_no = #{batchNo,jdbcType=VARCHAR},",
          "case_no = #{caseNo,jdbcType=VARCHAR},",
          "custom_no = #{customNo,jdbcType=VARCHAR},",
          "uid = #{uid,jdbcType=VARCHAR},",
          "mobile = #{mobile,jdbcType=VARCHAR},",
          "phone_num = #{phoneNum,jdbcType=INTEGER},",
          "idno = #{idno,jdbcType=VARCHAR},",
          "idno_md5 = #{idnoMd5,jdbcType=VARCHAR},",
          "custom_name = #{customName,jdbcType=VARCHAR},",
          "repair_status = #{repairStatus,jdbcType=VARCHAR},",
          "created_at = #{createdAt,jdbcType=TIMESTAMP},",
          "created_by = #{createdBy,jdbcType=VARCHAR},",
          "updated_at = #{updatedAt,jdbcType=TIMESTAMP},",
          "updated_by = #{updatedBy,jdbcType=VARCHAR}",
        "where id = #{id,jdbcType=BIGINT}"
    })
    int updateByPrimaryKey(RepairBatchDetail record);

    int insertBatch(@Param("batchNo") String batchNo, @Param("list") List<RepairBatchDetail> record);

    List<BatchDetailListResp> list(@Param("param") BatchDetailListReq listReq);

    List<String> selectCountByUids(@Param("list") List<RepairBatchDetail> listReq);

    int updateByIdnoMd5(@Param("batchNo") String batchNo,@Param("idnoMd5") String idnoMd5,@Param("repairStatus") String repairStatus,@Param("caseNo") String caseNo,@Param("repairNum") Integer repairNum);

    @Select({
            "select  batch_no,case_no, custom_no, uid, custom_name,repair_status, updated_at, phone_num",
            "from repair_batch_detail",
            "where batch_no = #{batchNo}"
    })
    @ResultMap("BaseResultMap")
    List<RepairBatchDetail> selectByBatchId(@Param("batchNo") String batchNo);

}