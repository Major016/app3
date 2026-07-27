package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * ChannelType
 * @Author chengyuanbo
 * @Description 剔除渠道类型
 * @Date 2020/11/26 10:15
 **/
public enum ChannelType implements EnumMessage{

    @ApiModelProperty("全渠道")
    ALL,
    @ApiModelProperty("自催")
    SELF,
    @ApiModelProperty("外包")
    OUTER,
    @ApiModelProperty("诉讼")
    LAWSUIT,
    @ApiModelProperty("短信")
    MESSAGE,
    @ApiModelProperty("邮件")
    MAIL,
    @ApiModelProperty("微信")
    WECHAT,
    @ApiModelProperty("APP")
    APP,
    @ApiModelProperty("催收机器人")
    ROBOT

}
