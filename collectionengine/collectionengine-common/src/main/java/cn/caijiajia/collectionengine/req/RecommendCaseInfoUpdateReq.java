package cn.caijiajia.collectionengine.req;

import cn.caijiajia.collectionengine.common.constant.RecommendCaseScene;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.PositiveOrZero;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendCaseInfoUpdateReq {
    /**
     * 场景
     */
    private String scene;
    /**
     * 案件号
     */
    @NotBlank(message = "caseNumber is not null")
    private String caseNumber;
    /**
     * 案件状态
     */
    private String caseStatus;
    /**
     * 催收员Id
     */
    private Long recentCollectorId;
}
