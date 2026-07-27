package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanTrialResultMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanTrialResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * MeasurePlanTrialResultDAO
 *
 * @author shijianpeng
 */
public interface MeasurePlanTrialResultDAO extends MeasurePlanTrialResultMapper {

    /**
     * 根据TaskId查询
     *
     * @param taskId taskId
     * @return List<MeasurePlanTrialResult>
     */
    List<MeasurePlanTrialResult> selectByTaskId(@Param("taskId") String taskId);

    /**
     * 根据TaskId统计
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
    void batchInsertSelective(@Param("list") List<MeasurePlanTrialResult> list);

    /**
     * 批量更新
     *
     * @param list list
     */
    void batchUpdateSelective(@Param("list") List<MeasurePlanTrialResult> list);

}
