package cn.caijiajia.collectionengine.resp;

import cn.caijiajia.collectionengine.common.constant.CaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author dengyuanshuai
 * @Description
 * @Date 2022/12/13
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecommendCaseInfoResp {
    /**
     * 推荐的案件号
     */
    private String caseNumber;
    /**
     * 规则码
     */
    private String ruleCode;
    /**
     * uid
     */
    private String uid;
    /**
     * 当日推荐剩余次数
     */
    private Long recommendCountLeft;

    /**
     * 案件状态
     */
    private CaseStatusEnum caseStatus;
    /**
     * 催收员Id
     */
    private Long recentCollectorId;
}
