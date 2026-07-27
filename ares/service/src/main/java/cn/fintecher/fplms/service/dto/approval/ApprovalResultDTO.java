package cn.fintecher.fplms.service.dto.approval;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 审批结果
 *
 * @author shijianpeng
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalResultDTO implements Serializable {
    private static final long serialVersionUID = -5992767236426949455L;
    /**
     * 审批号
     */
    private String applyNo;
    /**
     * 审核结果
     */
    private ApplyStatus applyStatus;
}
