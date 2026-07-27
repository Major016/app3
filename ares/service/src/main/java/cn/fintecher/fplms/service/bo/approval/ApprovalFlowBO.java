package cn.fintecher.fplms.service.bo.approval;

import cn.fintecher.fplms.common.enums.OverdueUnit;
import cn.fintecher.fplms.common.enums.SendMsgFlag;
import cn.fintecher.fplms.entity.domain.FlowNode;
import cn.fintecher.fplms.entity.domain.FlowNodeRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 审批流数据
 *
 * @author shijianpeng
 */
@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalFlowBO implements Serializable {
    private static final long serialVersionUID = -2182970058944934662L;
    /**
     * 任务code
     */
    private String taskCode;
    /**
     * 是否发送消息
     */
    private SendMsgFlag sendMsgFlag;
    /**
     * 过期时效(计数)
     */
    private Integer overdueNum;
    /**
     * 过期时效(单位)
     */
    private OverdueUnit overdueUnit;
    /**
     * 当前步数
     */
    private Integer currentStep;
    /**
     * 审批流节点
     */
    private List<FlowNode> flowNodeList;
    /**
     * 审批流节点角色
     */
    private List<FlowNodeRole> flowNodeRoleList;
}
