package cn.caijiajia.collectionmeasure.domain.measure.output;

import cn.caijiajia.collectionmeasure.domain.measure.MeasureIndexValue;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * MeasureReaderOutput
 *
 * @author shijianpeng
 */
@Data
public class MeasureReaderOutput implements Serializable {
    private static final long serialVersionUID = -8014178322188314006L;
    /**
     * 指标Code
     */
    private String indexCode;
    /**
     * 指标Value-加工正常
     */
    private List<MeasureIndexValue> measureIndexSucSourceValueList;
    /**
     * 指标Value-加工异常
     */
    private List<MeasureIndexValue> measureIndexErrorSourceValueList;
}
