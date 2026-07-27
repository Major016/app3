package cn.fintecher.fplms.common.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;

/**
 * AI剧本详情查询请求
 *
 * @author liuyafei
 * @date 2025/11/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AIScriptPointDetailReq {

    /**
     * 客户uid
     */
    @ApiModelProperty(value = "客户uid", required = true)
    @NotBlank(message = "客户UID不能为空")
    private String uid;

    /**
     * 流水号
     */
    @ApiModelProperty(value = "流水号")
    @NotBlank(message = "流水号不能为空")
    private String serialId;

    /**
     * 思路说明(用于定位具体的压力点)
     */
    @ApiModelProperty(value = "思路点说明", required = true)
    @NotBlank(message = "思路点不能为空")
    private String point;
}