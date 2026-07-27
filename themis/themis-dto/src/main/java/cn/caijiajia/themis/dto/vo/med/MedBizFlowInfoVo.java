package cn.caijiajia.themis.dto.vo.med;

import lombok.Data;

/**
 * 调解策略返回信息
 */
@Data
public class MedBizFlowInfoVo {
    /**
     * 是否分配
     */
    private Boolean isAllot;
    /**
     * 规则码
     */
    private String ruleCode;
    /**
     * 拒绝code
     */
    private String refuseCode;
    /**
     * 拒绝信息
     */
    private String refuseMsg;
    /**
     * 调解到期日期
     */
    private String expireDate;

    /**
     * 新老案标签
     */
    private String newFlag;

    /**
     * 否发送短信
     */
    private String smsTpl;

    /**
     * 客群码
     */
    private String sagCod;


}
