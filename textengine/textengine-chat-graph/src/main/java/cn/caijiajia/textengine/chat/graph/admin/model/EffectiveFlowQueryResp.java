package cn.caijiajia.textengine.chat.graph.admin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 查询流程生效版本响应。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EffectiveFlowQueryResp {

    /** 流程编码 */
    private String flowCode;

    /** 生效版本列表（DRY_RUN/GRAY/PUBLISHED 状态） */
    private List<FlowVersionWithSamplingModel> versions;
}
