package cn.caijiajia.collectionengine.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 推荐案件池Id信息
 *
 * @author shijianpeng
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RecommendCaseDto implements Serializable {
    private static final long serialVersionUID = -6370560979540992262L;
    /**
     * 推荐案件池Id
     */
    private Long id;
    /**
     * 客户号
     */
    private String caseNumber;
    /**
     * 模型评分
     */
    private Long score;
    /**
     * 随机值
     */
    private Double randomValue;
}
