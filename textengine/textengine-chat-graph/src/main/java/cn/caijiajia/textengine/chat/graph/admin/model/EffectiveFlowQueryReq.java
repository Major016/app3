package cn.caijiajia.textengine.chat.graph.admin.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * 查询流程生效版本请求。
 *
 * @author AI
 * @date 2026-05-09
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EffectiveFlowQueryReq {

    /** 流程编码 */
    @NotBlank(message = "flowCode不能为空")
    private String flowCode;
}
