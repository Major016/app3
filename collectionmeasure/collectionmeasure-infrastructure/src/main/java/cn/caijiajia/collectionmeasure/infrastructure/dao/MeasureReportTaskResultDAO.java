package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureReportTaskResultMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasureReportTaskResultDAO
 *
 * @author shijianpeng
 */
public interface MeasureReportTaskResultDAO extends MeasureReportTaskResultMapper {

    /**
     * 根据TaskId统计
     *
     * @param taskId taskId
     * @return int
     */
    int countByTaskId(@Param("taskId") String taskId);

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return List<MeasureReportTaskResult>
     */
    List<MeasureReportTaskResult> selectSimpleByTaskId(@Param("taskId") String taskId);

    /**
     * 批量写入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<MeasureReportTaskResult> list);

    /**
     * 批量更新
     *
     * @param list list
     */
    void batchUpdateSelective(@Param("list") List<MeasureReportTaskResult> list);
}