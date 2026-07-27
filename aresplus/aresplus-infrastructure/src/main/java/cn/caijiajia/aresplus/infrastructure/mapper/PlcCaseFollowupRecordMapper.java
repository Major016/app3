package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.call.CaseFollowupRecordBo;
import cn.caijiajia.aresplus.domain.bo.call.McpCallRecordBo;
import cn.caijiajia.aresplus.domain.vo.call.AiAutoRecordQueryVo;
import cn.caijiajia.aresplus.domain.vo.call.McpCallRecordQueryVo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCaseFollowupRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface PlcCaseFollowupRecordMapper extends BaseMapper<PlcCaseFollowupRecord> {

    /**
     * 选择性根据ID更新
     * @param record 实体记录
     * @return 结果
     */
    int updateByPrimaryKeySelective(PlcCaseFollowupRecord record);

    /**
     * 查询最近的电话码
     * @param caseNumber 案件号
     * @return 结果
     */
    PlcCaseFollowupRecord findFirstPhoneCode(@Param("caseNumber") String caseNumber);

    /**
     * 查询最近的电话码
     * @param vo 参数
     * @return 结果
     */
    List<McpCallRecordBo> queryFollowupForMcp(@Param("vo")McpCallRecordQueryVo  vo);

    /**
     * 查询电话总结流水
     *
     * @param vo vo
     * @return List<CaseFollowupRecordBo>
     */
    List<CaseFollowupRecordBo> queryFollowUpRecordList(@Param("vo") AiAutoRecordQueryVo vo);

    /**
     * 查询电话总结流水-统计
     *
     * @param vo vo
     * @return Long
     */
    Long queryFollowUpRecordList_COUNT(@Param("vo") AiAutoRecordQueryVo vo);

    /**
     * 根据callId查询
     * @param callId 通话记录id
     * @return 结果
     */
    PlcCaseFollowupRecord queryFollowUpByCallId(@Param("callId") String callId);

    /**
     * 根据callId查询
     *
     * @param callIdList callIdList
     * @return List<PlcCaseFollowupRecord>
     */
    List<PlcCaseFollowupRecord> selectSimpleByCallId(@Param("callIdList") List<String> callIdList);
}