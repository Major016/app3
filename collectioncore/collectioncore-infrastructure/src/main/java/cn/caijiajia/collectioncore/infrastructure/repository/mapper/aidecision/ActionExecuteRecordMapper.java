package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aidecision;


import cn.caijiajia.collectioncore.common.resp.aiaction.ActionExecuteCount;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ActionExecuteRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * 动作执行明细，含准入校验结果和渠道执行状态
 *
 * @author admin
 */
public interface ActionExecuteRecordMapper extends BaseMapper<ActionExecuteRecord> {

    /**
     * 统计指定动作当日执行次数和成功次数。
     *
     * @param caseId            案件号
     * @param uid               用户 ID
     * @param actionType        动作类型
     * @param scheduleDate      所属日期
     * @param ignoreStatus      忽略状态
     * @param successStatusList 成功状态列表
     * @return 动作执行统计
     */
    ActionExecuteCount countByActionAndScheduleDate(@Param("caseId") String caseId,
                                                    @Param("uid") String uid,
                                                    @Param("actionType") String actionType,
                                                    @Param("scheduleDate") Date scheduleDate,
                                                    @Param("ignoreStatus") String ignoreStatus,
                                                    @Param("successStatusList") List<String> successStatusList);
}
