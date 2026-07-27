package cn.caijiajia.collectionmeasure.infrastructure.dao;

import cn.caijiajia.collectionmeasure.infrastructure.mapper.MeasurePlanHistoryTaskDetailMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.MeasurePlanHistoryTaskDetail;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @author shijianpeng
 */
public interface MeasurePlanHistoryTaskDetailDAO extends MeasurePlanHistoryTaskDetailMapper {

    /**
     * batchInsertSelective
     *
     * @param measurePlanHistoryTaskDetailList measurePlanHistoryTaskDetailList
     */
    void batchInsertSelective(@Param("measurePlanHistoryTaskDetailList") List<MeasurePlanHistoryTaskDetail> measurePlanHistoryTaskDetailList);

}