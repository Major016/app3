package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Description 智能推荐规则码处理状态
 * @Date 2020/11/18 10:15
 **/
public enum RecommendRuleFlagStatus implements EnumMessage {

    @ApiModelProperty("可分案")
    READY,
    @ApiModelProperty("分案中")
    RUNING,
    @ApiModelProperty("分案完成")
    DONE;

    public static RecommendRuleFlagStatus findRuleFlagStatus(String ruleFlagStatus) {
        switch (ruleFlagStatus) {
            case "READY":
                return RecommendRuleFlagStatus.READY;
            case "RUNING":
                return RecommendRuleFlagStatus.RUNING;
            case "DONE":
                return RecommendRuleFlagStatus.DONE;
            default:
                return RecommendRuleFlagStatus.READY;
        }
    }
}
