package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasureReportTaskDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasureReportTaskDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasureReportTaskDetailDAO
 *
 * @author shijianpeng
 */
public interface MeasureReportTaskDetailDAO extends MeasureReportTaskDetailMapper {
    /**
     * 根据TaskId、PlanCode查询
     *
     * @param taskId   任务Id
     * @param planCode 方案Code
     * @return List<MeasureReportTaskDetail>
     */
    List<MeasureReportTaskDetail> selectSimpleByTaskIdAndPlanCode(@Param("taskId") String taskId, @Param("planCode") String planCode);

    /**
     * 批量插入
     *
     * @param list list
     */
    void batchInsertSelective(@Param("list") List<MeasureReportTaskDetail> list);

    /**
     * 批量更新
     *
     * @param list list
     */
    void batchUpdateSelective(@Param("list") List<MeasureReportTaskDetail> list);
}