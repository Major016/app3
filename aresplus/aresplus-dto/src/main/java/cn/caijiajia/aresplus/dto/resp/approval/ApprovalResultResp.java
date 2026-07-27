package cn.caijiajia.aresplus.dto.resp.approval;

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
public class ApprovalResultResp implements Serializable {
    private static final long serialVersionUID = -5992767236426949455L;
    /**
     * 审批号
     */
    private String applyNo;
    /**
     * 审批类型
     */
    private String applyCategory;
    /**
     * 审核结果
     */
    private String applyStatus;
}
