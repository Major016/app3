package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureReportTaskMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTask;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasureReportTaskDAO
 *
 * @author shijianpeng
 */
public interface MeasureReportTaskDAO extends MeasureReportTaskMapper {
    /**
     * 根据绩效id获取绩效任务，可获取最新的limit条
     * @param reportId    绩效id
     * @param limit 条数
     * @return List<MeasureReportTask>
     */
    List<MeasureReportTask> getTaskByReportId(@Param("reportId") Long reportId, @Param("limit") Integer limit);

    /**
     * 查询任务
     *
     * @param taskId taskId
     * @return MeasureReportTask
     */
    MeasureReportTask selectByTaskId(@Param("taskId") String taskId);
}