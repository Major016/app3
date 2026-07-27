package cn.caijiajia.aresplus.domain.bo.approval;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * 审批流配置数据
 *
 * @author shijianpeng
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ApprovalFlowBo implements Serializable {
    private static final long serialVersionUID = -2182970058944934662L;
    /**
     * 任务code
     */
    private String taskCode;
    /**
     * 是否发送消息
     */
    private String sendMsgFlag;
    /**
     * 过期时效(计数)
     */
    private Integer overdueNum;
    /**
     * 过期时效(单位)
     */
    private String overdueUnit;
    /**
     * 当前步数
     */
    private Integer currentStep;
    /**
     * 审批流步骤
     */
    private List<ApprovalFlowNodeBo> flowNodeList;
}
