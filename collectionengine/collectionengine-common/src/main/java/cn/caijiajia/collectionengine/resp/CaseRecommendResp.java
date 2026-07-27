package cn.caijiajia.collectionengine.resp;

import cn.caijiajia.collectionengine.common.constant.CaseStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 案件推荐响应
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseRecommendResp implements Serializable {
    private static final long serialVersionUID = 6899521674800030390L;
    /**
     * 状态码
     */
    private Integer code;
    /**
     * 状态信息
     */
    private String message;
    /**
     * 推荐的案件号
     */
    private String caseNumber;
    /**
     * 规则码
     */
    private String ruleCode;
    /**
     * 推荐的联系人id	预留，本次留空
     */
    private List<Object> contactId;
    /**
     * 当日推荐剩余次数
     */
    private Long recommendCountLeft;

    /**
     * 案件状态
     */
    private CaseStatusEnum caseStatus;
}
