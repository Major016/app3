package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanTaskMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTask;
import org.apache.ibatis.annotations.Param;

import java.util.Date;
import java.util.List;

/**
 * MeasurePlanTaskDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanTaskDAO extends MeasurePlanTaskMapper {

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return MeasurePlanTask
     */
    MeasurePlanTask selectByTaskId(@Param("taskId") String taskId);

    /**
     * 根据status查询Id
     *
     * @param status status
     * @return MeasurePlanTask
     */
    List<Long> selectIdByStatus(@Param("status") String status);

    /**
     * 根据taskIds和status查询
     *
     * @param taskIds taskId
     * @param status  status
     * @return int
     */
    int countByTaskIdAndStatus(@Param("taskIds") List<String> taskIds, @Param("status") String status);

    /**
     * 根据计划code和月份查询成功任务
     * @param planCode 计划code
     * @param startDate 开始时间
     * @param endDate   结束时间
     * @return MeasurePlanTask
     */
    MeasurePlanTask getSuccessTaskByMonth(@Param("planCode") String planCode,
                                          @Param("startDate") Date startDate,
                                          @Param("endDate") Date endDate);
}
