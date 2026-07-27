package cn.caijiajia.collectionmeasure.domain.measure;

import lombok.Data;

import java.io.Serializable;

/**
 * 方案信息
 *
 * @author shijianpeng
 */
@Data
public class MeasurePlanBO implements Serializable {
    private static final long serialVersionUID = -8656882747789267918L;
    /**
     * 方案名称
     */
    private String planName;
    /**
     * 方案Code
     */
    private String planCode;
    /**
     * 计算类型
     */
    private String calculateType;
}
