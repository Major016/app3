package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanTaskResultMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTaskResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasurePlanTaskResultDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanTaskResultDAO extends MeasurePlanTaskResultMapper {

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return List<MeasurePlanTaskResult>
     */
    List<MeasurePlanTaskResult> selectSimpleByTaskId(@Param("taskId") String taskId);

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return List<MeasurePlanTaskResult>
     */
    List<MeasurePlanTaskResult> selectByTaskId(@Param("taskId") String taskId);

    /**
     * 根据taskId、工号查询
     *
     * @param taskId             taskId
     * @param employeeNumberList 员工工号
     * @return List<MeasurePlanTaskResult>
     */
    List<MeasurePlanTaskResult> selectByTaskIdAndEmployeeNumber(@Param("taskId") String taskId, @Param("employeeNumberList") List<String> employeeNumberList);

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return int
     */
    int countByTaskId(@Param("taskId") String taskId);

    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<MeasurePlanTaskResult> list);

    /**
     * 批量更新
     *
     * @param list list
     */
    void batchUpdateSelective(@Param("list") List<MeasurePlanTaskResult> list);

}
