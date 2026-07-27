package cn.caijiajia.collectionmeasure.domain.measure.output;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * MeasureProcessorOutput
 *
 * @author shijianpeng
 */
@Data
public class MeasureProcessorOutput implements Serializable {
    private static final long serialVersionUID = 6575703631673392953L;
    /**
     * 指标Code
     */
    private String indexCode;
    /**
     * 指标计算结果
     */
    private List<MeasureIndexValue> measureIndexTargetValueList;
}
