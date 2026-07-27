package cn.fintecher.fplms.service.dto.approval;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 审批
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalDTO implements Serializable {
    private static final long serialVersionUID = -226619549475147856L;
    /**
     * 审批号
     */
    private String applyNo;
    /**
     * 当前步骤
     */
    private Integer step;
    /**
     * 审核结果
     */
    private ApplyStatus applyStatus;
    /**
     * 审批意见
     */
    private String approvalOpinion;
}
