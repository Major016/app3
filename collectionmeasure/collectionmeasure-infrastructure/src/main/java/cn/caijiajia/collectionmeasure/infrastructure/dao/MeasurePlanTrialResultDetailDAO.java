package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanTrialResultDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialResultDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasurePlanTrialResultDetailDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanTrialResultDetailDAO extends MeasurePlanTrialResultDetailMapper {

    /**
     * 根据任务Id、指标Code查询
     *
     * @param taskId    任务Id
     * @param indexCode 指标Code
     * @return List<MeasurePlanTrialResultDetail>
     */
    List<MeasurePlanTrialResultDetail> selectSimpleByTaskIdAndIndexCode(@Param("taskId") String taskId, @Param("indexCode") String indexCode);

    /**
     * 根据任务Id、员工工号查询
     *
     * @param taskId             任务Id
     * @param employeeNumberList 员工工号
     * @return List<MeasurePlanTrialResultDetail>
     */
    List<MeasurePlanTrialResultDetail> selectByTaskIdAndEmployeeNumbers(@Param("taskId") String taskId, @Param("employeeNumberList") List<String> employeeNumberList);

    /**
     * 根据任务Id查询
     *
     * @param taskId 任务Id
     * @return List<MeasurePlanTrialResultDetail>
     */
    List<MeasurePlanTrialResultDetail> selectByTaskId(@Param("taskId") String taskId);

    /**
     * 根据任务Id查询指标Code
     *
     * @param taskId 任务Id
     * @return List<String>
     */
    List<String> selectIndexCodeByTaskId(@Param("taskId") String taskId);

    /**
     * 批量插入
     *
     * @param trialResultDetailList trialResultDetailList
     */
    void batchInsertSelective(@Param("trialResultDetailList") List<MeasurePlanTrialResultDetail> trialResultDetailList);

    /**
     * 批量更新
     *
     * @param trialResultDetailList trialResultDetailList
     */
    void batchUpdateSelective(@Param("trialResultDetailList") List<MeasurePlanTrialResultDetail> trialResultDetailList);

}
