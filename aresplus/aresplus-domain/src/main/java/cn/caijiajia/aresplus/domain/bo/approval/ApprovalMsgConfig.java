package cn.caijiajia.aresplus.domain.bo.approval;

import lombok.Data;
import org.springframework.util.CollectionUtils;

import java.io.Serializable;
import java.util.Collections;
import java.util.List;

/**
 * 审批消息配置
 *
 * @author shijianpeng
 */
@Data
public class ApprovalMsgConfig implements Serializable {
    private static final long serialVersionUID = 5284481689274696896L;
    /**
     * 审批中消息-黑名单
     */
    private List<String> pendingBlackList;
    /**
     * 审批通过消息-黑名单
     */
    private List<String> passMsgBlackList;
    /**
     * 审批拒绝消息-黑名单
     */
    private List<String> rejectMsgBlackList;
    /**
     * 审批过期消息-黑名单
     */
    private List<String> overdueMsgBlackList;
    /**
     * 待系统审批事件Code(不配置不发)
     */
    private String waitSystemApproveEventCode;

    /**
     * defaultConfig
     *
     * @return ApprovalMsgConfig
     */
    public static ApprovalMsgConfig defaultConfig() {
        ApprovalMsgConfig config = new ApprovalMsgConfig();
        config.setPassMsgBlackList(Collections.singletonList("OUTER_REDUCTION"));
        return config;
    }

    /**
     * 是否不在审批中消息-黑名单中
     *
     * @param applyCategory 审批类型
     * @return boolean true 是 false 否
     */
    public boolean isNotInPendingBlackList(String applyCategory) {
        return this.isNotInMsgBlackList(applyCategory, pendingBlackList);
    }

    /**
     * 是否不在审批通过消息-黑名单中
     *
     * @param applyCategory 审批类型
     * @return boolean true 是 false 否
     */
    public boolean isNotInPassMsgBlackList(String applyCategory) {
        return this.isNotInMsgBlackList(applyCategory, passMsgBlackList);
    }

    /**
     * 是否不在审批拒绝消息-黑名单中
     *
     * @param applyCategory 审批类型
     * @return boolean true 是 false 否
     */
    public boolean isNotInRejectMsgBlackList(String applyCategory) {
        return this.isNotInMsgBlackList(applyCategory, rejectMsgBlackList);
    }

    /**
     * 是否不在审批过期消息-黑名单中
     *
     * @param applyCategory 审批类型
     * @return boolean true 是 false 否
     */
    public boolean isNotInOverdueMsgBlackList(String applyCategory) {
        return this.isNotInMsgBlackList(applyCategory, overdueMsgBlackList);
    }

    /**
     * 是否不在消息-黑名单中
     *
     * @param applyCategory 审批类型
     * @param blackList     黑名单
     * @return boolean true 是 false 否
     */
    private boolean isNotInMsgBlackList(String applyCategory, List<String> blackList) {
        if (CollectionUtils.isEmpty(blackList)) {
            return true;
        }
        return !blackList.contains(applyCategory);
    }

}
