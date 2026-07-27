package cn.caijiajia.collectionmeasure.domain.measure.output;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * MeasureCalculateOutput
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MeasureCalculateOutput implements Serializable {
    private static final long serialVersionUID = 752470524424395800L;
    /**
     * 结果：true 成功 false 失败
     */
    private Boolean result;
    /**
     * 错误信息
     */
    private String msg;
}
