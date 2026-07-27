package cn.fintecher.fplms.common.model.response;


import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * AI剧本列表响应(script内容截断30字符)
 *
 * @author liuyafei
 * @date 2025/11/28
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AIScriptListResp {

    /**
     * 生成状态
     */
    @ApiModelProperty(value = "生成状态: SUCCESS-成功, PROCESSING-处理中, FAILURE-失败")
    private String generateStatus;

    /**
     * 客户uid
     */
    @ApiModelProperty(value = "客户uid")
    private String uid;

    /**
     * 流水号
     */
    @ApiModelProperty(value = "流水号")
    private String serialId;

    /**
     * 生成时间
     */
    @ApiModelProperty(value = "生成时间")
    private Date generateTime;

    /**
     * 业务来源
     */
    @ApiModelProperty(value = "业务来源")
    private String source;

    /**
     * 角色
     */
    @ApiModelProperty(value = "沟通身份")
    private String character;

    /**
     * 目标对象
     */
    @ApiModelProperty(value = "拨打目标")
    private String target;

    /**
     * 压力点列表(script内容截断)
     */
    @ApiModelProperty(value = "压力点列表")
    private List<PressurePointSummary> pressurePoints;

    /**
     * 压力点概要信息
     */
    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class PressurePointSummary {
        /**
         * 压力点-思路点
         */
        @ApiModelProperty(value = "压力点-思路")
        private String point;

        /**
         * 话术列表(每条最多30字符,超出显示...)
         */
        @ApiModelProperty(value = "话术列表(截断)")
        private List<String> scriptSummary;
    }
}
