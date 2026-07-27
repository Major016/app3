package cn.caijiajia.collectionmeasure.application.service.compute;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComputeContextInfo {

    /**
     * 条件表达式
     */
    private String expression;
    /**
     * 表达式参数
     */
    private Map<String, Object> paramsMap;
    /**
     * 是否缓存
     */
    private boolean cached;
}
