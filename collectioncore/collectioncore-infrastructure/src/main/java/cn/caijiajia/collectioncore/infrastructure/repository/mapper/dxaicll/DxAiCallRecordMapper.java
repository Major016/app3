package cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll;


import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * Title: DxAiCallChatLog
 * Description: DxAiCallChatLog
 * Copyright: 数禾科技 Copyright(c) 2024-09-04
 *
 * @author andone1024
 */
public interface DxAiCallRecordMapper extends BaseMapper<DxAiCallRecord> {
    /**
     * 根据业务流水号查询机器人外呼记录
     *
     * @param robotVersionId
     * @return 机器人版本表主键id
     */
    @Select("SELECT biz_serial as bizSerial,updated_at as updatedAt from dx_ai_call_record where robot_version_id = #{robotVersionId} order by created_at desc limit 1")
    AiCallRecord selectBizSerial(@Param("robotVersionId") Long robotVersionId);
}