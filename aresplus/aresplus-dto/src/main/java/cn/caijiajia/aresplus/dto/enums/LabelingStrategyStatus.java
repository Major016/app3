package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author fancheng
 * @Date 15:14 2019/7/23
 * @Param
 * @return
 * @Description 催收队列的枚举
 **/
public enum LabelingStrategyStatus implements EnumMessage {
    //就绪
    @ApiModelProperty("就绪")
    READY,
    @ApiModelProperty("已发布")
    PUBLISHED,
    @ApiModelProperty("已作废")
    ABOLISHED,
    @ApiModelProperty("已终止")
    TERMINATED,
    @ApiModelProperty("运行中")
    RUNNING,
}
