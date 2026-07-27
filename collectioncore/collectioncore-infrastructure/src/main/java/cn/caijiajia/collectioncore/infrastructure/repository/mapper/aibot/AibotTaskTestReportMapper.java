package cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot;


import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotTaskTestReport;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 测试报告mapper
 * 创建日期：2026/04/01
 * 作者：pf
 */
@Component
public interface AibotTaskTestReportMapper extends BaseMapper<AibotTaskTestReport> {

    /**
     * 根据任务记录号查询测试报告
     *
     * @param taskRecordNo 任务记录号
     * @return 测试报告
     */
    AibotTaskTestReport selectByTaskRecordNo(@Param("taskRecordNo") String taskRecordNo);

    /**
     * 根据机器人ID和版本号查询测试报告列表
     *
     * @param aiRobotId 机器人ID
     * @param aiRobotVersion 机器人版本号
     * @return 测试报告列表
     */
    List<AibotTaskTestReport> selectByAiRobotIdAndVersion(
            @Param("aiRobotId") String aiRobotId,
            @Param("aiRobotVersion") Integer aiRobotVersion
    );

    /**
     * 根据机器人ID查询所有测试报告
     *
     * @param aiRobotId 机器人ID
     * @return 测试报告列表
     */
    List<AibotTaskTestReport> selectByAiRobotId(@Param("aiRobotId") String aiRobotId);

    /**
     * 根据测试结果查询测试报告列表
     *
     * @param testResult 测试结果
     * @param tenant 租户
     * @return 测试报告列表
     */
    List<AibotTaskTestReport> selectByTestResult(
            @Param("testResult") Integer testResult,
            @Param("tenant") String tenant
    );

    /**
     * 根据任务记录号删除测试报告
     *
     * @param taskRecordNo 任务记录号
     * @return 删除的记录数
     */
    int deleteByTaskRecordNo(@Param("taskRecordNo") String taskRecordNo);

    /**
     * 批量删除测试报告
     *
     * @param taskRecordNos 任务记录号列表
     * @return 删除的记录数
     */
    int batchDeleteByTaskRecordNos(@Param("taskRecordNos") List<String> taskRecordNos);

    /**
     * 更新测试报告和结果
     *
     * @param taskRecordNo 任务记录号
     * @param testReport 测试报告内容
     * @param testResult 测试结果
     * @param updatedBy 更新人
     * @return 更新的记录数
     */
    int updateTestReportByTaskRecordNo(
            @Param("taskRecordNo") String taskRecordNo,
            @Param("testReport") String testReport,
            @Param("testResult") Integer testResult,
            @Param("updatedBy") String updatedBy
    );
}
