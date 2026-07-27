package cn.caijiajia.collectionengine.bo;

import lombok.Data;

import java.io.Serializable;

/**
 * 规则码上限
 *
 * @author shijianpeng
 */
@Data
public class CaseRuleCodeUpperLimitBo implements Serializable {
    private static final long serialVersionUID = -8216637530970380301L;
    /**
     * 规则码
     */
    private String ruleCode;
    /**
     * 上限
     */
    private Integer upperLimit;
    /**
     * 替换规则码
     */
    private String replaceRuleCode;
}
