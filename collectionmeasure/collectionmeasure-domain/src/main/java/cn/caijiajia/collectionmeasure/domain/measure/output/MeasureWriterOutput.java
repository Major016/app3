package cn.caijiajia.collectionmeasure.domain.measure.output;

import lombok.Data;

import java.io.Serializable;

/**
 * MeasureWriterOutput
 *
 * @author shijianpeng
 */
@Data
public class MeasureWriterOutput implements Serializable {
    private static final long serialVersionUID = -5230143388630032606L;
    /**
     * 是否成功：true 是 false 否
     */
    private Boolean success;
}
