package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanTrialTaskMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialTask;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasurePlanTrialTaskDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanTrialTaskDAO extends MeasurePlanTrialTaskMapper {

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return MeasurePlanTrialTask
     */
    MeasurePlanTrialTask selectByTaskId(@Param("taskId") String taskId);

    /**
     * 根据taskIds和status查询
     *
     * @param taskIds taskId
     * @param status  status
     * @return int
     */
    int countByTaskIdAndStatus(@Param("taskIds") List<String> taskIds, @Param("status") String status);
}
