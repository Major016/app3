package cn.caijiajia.aresplus.domain.bo.approval;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.List;

/**
 * @author shijianpeng
 */
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ApprovalFlowNodeBo implements Serializable {
    private static final long serialVersionUID = -7314784359811305680L;
    /**
     * 任务Code
     */
    private String taskCode;
    /**
     * 步骤
     */
    private Integer step;
    /**
     * 步骤
     */
    private String nodeCode;
    /**
     * 审批对象：ROLE-角色,SYSTEM-系统
     */
    private String type;
    /**
     * 审批权限：DEPARTMENT-该角色所在机构及子机构，ROLE-仅角色
     */
    private String applyAuth;
    /**
     * 审批流步骤角色
     */
    private List<Long> roleIdList;
}
