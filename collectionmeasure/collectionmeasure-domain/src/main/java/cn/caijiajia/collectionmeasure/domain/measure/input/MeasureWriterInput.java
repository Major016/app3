package cn.caijiajia.collectionmeasure.domain.measure.input;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexTreeVo;
import cn.caijiajia.collectionmeasure.domain.measure.MeasureTask;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureProcessorOutput;
import cn.caijiajia.collectionmeasure.domain.measure.output.MeasureReaderOutput;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * MeasureWriterInput
 *
 * @author shijianpeng
 */
@Data
public class MeasureWriterInput implements Serializable {
    private static final long serialVersionUID = -9120544608496069207L;
    /**
     * Task
     */
    private MeasureTask measureTask;
    // 通用测算用
    /**
     * 当前层指标
     */
    private MeasureIndexTreeVo currentMeasureIndex;
    // 方案测算用
    /**
     * 员工
     */
    private List<String> employeeList;
    // 详单测算用
    /**
     * 读结果
     */
    private List<MeasureReaderOutput> readerOutputList;
    /**
     * 指标计算结果
     */
    private MeasureProcessorOutput processorOutput;
}
