package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBpmLog;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * BPM审批流水 Mapper 接口
 * <p>
 * 参照 AiRobotBaseInfoMapper 的实现风格，
 * 提供基于 BaseMapper 的通用 CRUD 能力及业务自定义方法。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Component
public interface AiRobotBpmLogMapper extends BaseMapper<AiRobotBpmLog> {

    /**
     * 插入BPM审批流水
     *
     * @param aiRobotBpmLog 审批流水记录
     * @return 影响行数
     */
    int insertAiRobotBpmLog(AiRobotBpmLog aiRobotBpmLog);

    /**
     * 根据机器人ID和版本号查询审批流水（按 created_at DESC）
     *
     * @param aiRobotId 机器人唯一ID
     * @param version   版本号
     * @return 审批流水列表
     */
    List<AiRobotBpmLog> selectByAiRobotIdAndVersion(@Param("aiRobotId") String aiRobotId,
                                                     @Param("version") Integer version);

    /**
     * 根据机器人ID查询最近一条审批流水
     *
     * @param aiRobotId 机器人唯一ID
     * @return 最近一条审批流水，不存在返回 null
     */
    AiRobotBpmLog selectLatestByAiRobotId(@Param("aiRobotId") String aiRobotId);

    /**
     * 根据BPM工单号查询审批流水（BPM回调时使用）
     *
     * @param bpmProcessNo BPM工单号
     * @return 审批流水，不存在返回 null
     */
    AiRobotBpmLog selectByBpmProcessNo(@Param("bpmProcessNo") String bpmProcessNo);

    /**
     * 根据BPM工单号更新审批状态（BPM回调时使用）
     *
     * @param bpmProcessNo BPM工单号
     * @param status       新状态
     * @param updatedBy    更新人
     * @return 影响行数
     */
    int updateStatusByBpmProcessNo(@Param("bpmProcessNo") String bpmProcessNo,
                                   @Param("status") Integer status,
                                   @Param("updatedBy") String updatedBy);

    /**
     * 根据机器人ID和版本号更新审批状态
     *
     * @param aiRobotId 机器人唯一ID
     * @param version   版本号
     * @param status    新状态
     * @param updatedBy 更新人
     * @return 影响行数
     */
    int updateStatusByAiRobotIdAndVersion(@Param("aiRobotId") String aiRobotId,
                                          @Param("version") Integer version,
                                          @Param("status") Integer status,
                                          @Param("updatedBy") String updatedBy);

    /**
     * 查询指定机器人ID在审批中的流水（status=3）
     *
     * @param aiRobotId 机器人唯一ID
     * @return 审批中的流水列表
     */
    List<AiRobotBpmLog> selectApprovingByAiRobotId(@Param("aiRobotId") String aiRobotId);
}
