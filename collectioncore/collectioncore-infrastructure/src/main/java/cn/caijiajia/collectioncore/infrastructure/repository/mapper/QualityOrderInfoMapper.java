package cn.caijiajia.collectioncore.infrastructure.repository.mapper;

import cn.caijiajia.collectioncore.common.vo.QualityOrderInfoItem;
import cn.caijiajia.collectioncore.common.req.QualityOrderInfoQueryReq;
import cn.caijiajia.collectioncore.common.resp.QualityOrderInfoQueryResp;
import cn.caijiajia.collectioncore.common.vo.QualityItemCodeInfoVo;
import cn.caijiajia.collectioncore.common.vo.QualityOrderSelfParamVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityOrderInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Date;
import java.util.List;

public interface QualityOrderInfoMapper extends BaseMapper<QualityOrderInfo> {


    /**
     * 根据状态及数量查询订单列表
     * @return
     */
    @Select("SELECT ord.plan_biz_serial as planBizSerial,ord.action_serial as actionSerial,ord.task_id as taskId,ord.external_biz_serial as externalBizSerial,ord.quality_order_no as qualityOrderNo, " +
            " ord.quality_item_code as qualityItemCode,ord.biz_scene_code as bizSceneCode,tenant,ord.liable_staff_id as liableStaffId,ord.liable_staff_name as liableStaffName,ord.union_page_code as unionPageCode," +
            " ord.union_page_pk_value as unionPagePkValue,ord.quality_order_status as qualityOrderStatus,ord.bpm_illegal_result as bpmIllegalResult,ord.created_at as createdAt,ord.updated_at as updatedAt " +
            "  FROM quality_order_info ord WHERE ord.quality_order_status = #{orderStatus}" +
            "   AND ord.created_at > #{basDate} AND ord.created_at < DATE_SUB(NOW(), INTERVAL 5 MINUTE) ORDER BY ord.created_at ASC LIMIT #{nums} "
    )
    List<QualityOrderInfo> selectLimitByOrderStatus(@Param("orderStatus") String orderStatus, @Param("basDate") Date basDate, @Param("nums") int nums);

    @Select("SELECT\n" +
            "ite.illegal_item_name AS illegalItemName,\n" +
            "ite.illegal_level AS illegalLevel,\n" +
            "icd.classify_name AS classifyName,\n" +
            "icd.classify_code AS classifyCode,\n" +
            "itr.quality_item_flag AS itemFlag\n" +
            "FROM\n" +
            "quality_order_illegal_item_record itr\n" +
            "LEFT JOIN quality_illegal_item_define ite ON itr.illegal_item_code = ite.illegal_item_code\n" +
            "INNER JOIN quality_illegal_classify_define icd ON icd.classify_code = ite.classify_code WHERE itr.quality_order_no= #{qualityOrderNo}\n" +
            "AND\titr.quality_item_flag=#{qualityItemFlag} GROUP BY itr.illegal_item_code")
    List<QualityItemCodeInfoVo> selectByQualityItemCode(@Param("qualityOrderNo") String qualityOrderNo,@Param("qualityItemFlag") String qualityItemFlag);

    @Select("SELECT spr.quality_order_no AS qualityOrderNo,spd.self_param_code AS selfParamCode," +
            "spd.self_param_name AS selfParamName, " +
            "spr.self_param_input_value AS selfParamValues,spd.self_param_type AS selfParamType " +
            "FROM quality_order_self_param_record spr INNER JOIN quality_self_param_define spd " +
            "ON spr.self_param_code=spd.self_param_code AND spd.enabled_status=1 " +
            "WHERE spr.quality_order_no =#{qualityOrderNo} ORDER BY spr.id ASC ")
    List<QualityOrderSelfParamVo> getSelfParamList(@Param("qualityOrderNo") String qualityOrderNo);

    /**
     * 根据业务场景等条件查询列表
     * @return
     *
     */
    List<QualityOrderInfoQueryResp> selectByConditions(QualityOrderInfoQueryReq queryReq);

    @Select("select qoi.id as qualityOrderInfoId,qoi.quality_order_no AS qualityOrderNo,qoi.bpm_process_key AS bpmProcessKey,qofr.bpm_instance_no as processInstId\n" +
            "from quality_order_info as qoi INNER JOIN quality_order_flow_record AS qofr ON qoi.quality_order_no = qofr.quality_order_no\n" +
            "WHERE qoi.quality_order_status = #{qualityOrderStatus}\n" +
            "ORDER BY qoi.created_at ASC")
    List<QualityOrderInfoItem> selectByOrderStatus(@Param("qualityOrderStatus") String qualityOrderStatus);
}