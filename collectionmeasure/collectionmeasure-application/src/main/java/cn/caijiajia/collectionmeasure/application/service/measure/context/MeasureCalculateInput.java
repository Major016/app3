package cn.caijiajia.collectionmeasure.application.service.measure.context;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasurePlanBO;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/7/14 14:48
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeasureCalculateInput {
    /**
     * 任务【只读】
     */
    private MeasureTask measureTask;
    // 方案测算用
    /**
     * 方案试跑范围【只读】
     */
    private List<String> employees;
    /**
     * 当前层指标【只读】
     */
    private MeasureIndexTreeVo currentMeasureIndex;
    // 详单测算用
    /**
     * 测算方案【只读】
     */
    private List<MeasurePlanBO> measurePlans;
}
