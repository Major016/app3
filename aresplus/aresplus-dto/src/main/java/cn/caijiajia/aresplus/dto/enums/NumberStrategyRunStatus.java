package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 号码策略执行状态
 * @Author: qiumingli3368
 * @Date: 2024-11-28 11:44
 * @Description: 号码策略执行状态
 */
public enum NumberStrategyRunStatus implements EnumMessage {
//待审核
    @ApiModelProperty("运行中")
    RUNNING,
    //调账成功
    @ApiModelProperty("成功")
    SUCCESS,
    //调账失败
    @ApiModelProperty("失败")
    FAIL

}
