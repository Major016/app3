package cn.caijiajia.collectionmeasure.domain.measure;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComputeIndexResult {

    /**
     * 编译后的Code表达式
     */
    private String expression;
    /**
     * 指标计算的级别
     */
    int level = 0;
    /**
     * 指标编译的错误信息
     */
    private String indexErrMsg;
}
