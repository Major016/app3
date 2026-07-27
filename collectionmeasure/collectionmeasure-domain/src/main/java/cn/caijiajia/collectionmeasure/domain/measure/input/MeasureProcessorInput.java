package cn.caijiajia.collectionmeasure.domain.measure.input;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import lombok.Data;

import java.io.Serializable;
import java.util.List;
import java.util.Set;

/**
 * MeasureProcessorInput
 *
 * @author shijianpeng
 */
@Data
public class MeasureProcessorInput implements Serializable {
    private static final long serialVersionUID = 6575703631673392953L;
    // 任务信息
    /**
     * Task
     */
    private MeasureTask measureTask;
    // 指标信息
    /**
     * 当前需要计算的指标
     */
    private MeasureIndexTreeVo currentMeasureIndex;
    /**
     * 指标读取值
     */
    private List<MeasureReaderOutput> readerOutputList;
    // 计算逻辑
    /**
     * 分组-要求计算逻辑
     */
    private Set<String> grouping;
}
