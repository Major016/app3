package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanHistoryTaskResultMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanHistoryTaskResult;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author shijianpeng
 */
public interface MeasurePlanHistoryTaskResultDAO extends MeasurePlanHistoryTaskResultMapper {

    /**
     * batchInsertSelective
     *
     * @param measurePlanHistoryTaskResultList measurePlanHistoryTaskResultList
     */
    void batchInsertSelective(@Param("measurePlanHistoryTaskResultList") List<MeasurePlanHistoryTaskResult> measurePlanHistoryTaskResultList);

}