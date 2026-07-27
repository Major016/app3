package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanTaskResultDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTaskResultDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasurePlanTaskResultDetailDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanTaskResultDetailDAO extends MeasurePlanTaskResultDetailMapper {

    /**
     * 根据任务Id、指标Code查询
     *
     * @param taskId    任务Id
     * @param indexCode 指标Code
     * @return List<MeasurePlanTaskResultDetail>
     */
    List<MeasurePlanTaskResultDetail> selectSimpleByTaskIdAndIndexCode(@Param("taskId") String taskId, @Param("indexCode") String indexCode);

    /**
     * 根据任务Id、员工工号查询
     *
     * @param taskId             任务Id
     * @param employeeNumberList 员工工号
     * @return List<MeasurePlanTaskResultDetail>
     */
    List<MeasurePlanTaskResultDetail> selectByTaskIdAndEmployeeNumbers(@Param("taskId") String taskId, @Param("employeeNumberList") List<String> employeeNumberList);

    /**
     * 根据任务Id查询指标Code
     *
     * @param taskId 任务Id
     * @return List<String>
     */
    List<String> selectIndexCodeByTaskId(@Param("taskId") String taskId);

    /**
     * 根据任务Id查询
     *
     * @param taskId 任务Id
     * @return List<MeasurePlanTaskResultDetail>
     */
    List<MeasurePlanTaskResultDetail> selectByTaskId(@Param("taskId") String taskId);

    /**
     * 批量插入
     *
     * @param taskResultDetailList taskResultDetailList
     */
    void batchInsertSelective(@Param("taskResultDetailList") List<MeasurePlanTaskResultDetail> taskResultDetailList);

    /**
     * 批量更新
     *
     * @param taskResultDetailList taskResultDetailList
     */
    void batchUpdateSelective(@Param("taskResultDetailList") List<MeasurePlanTaskResultDetail> taskResultDetailList);

}
