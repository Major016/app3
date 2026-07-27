package cn.caijiajia.aresplus.dto.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: guoqiang.ma
 * @Description: 需要发送的几种短信类型
 * @Date 2020/12/18
 */
public enum SmsType implements EnumMessage {
    //需要发送的几种短信类型
    //信贷记录报送提醒
    // value= sms_template表中的template_code的值
    @ApiModelProperty("312313")
    XD_JB_BS,
    //M1批量-个人逾期提醒
    @ApiModelProperty("3123131")
    M1_GR_TX,
    //M1批量-个人利益影响提醒
    @ApiModelProperty("32323")
    M1_GR_LY,
    //1批量-个人资信影响提醒
    @ApiModelProperty("43434543")
    PL_GR_ZX,
    //M1批量-息费提醒
    @ApiModelProperty("6567564")
    M1_PL_XF,
    //M1批量-合作影响提醒
    @ApiModelProperty("54543")
    M1_HZ_YX,
    //M2批量-个人逾期提醒
    @ApiModelProperty("656565")
    M2_HZ_YX,
    //M2批量-个人资信受损提醒
    @ApiModelProperty("967")
    M2_GR_ZX,
    //批量-缩期提醒
    @ApiModelProperty("46557")
    PL_SQ,
    //M1手工-个人逾期提醒
    @ApiModelProperty("765434")
    M1_SG_GR_YQ,
    //M2手工-个人逾期提醒
    @ApiModelProperty("090999")
    M2_SG_GR_YQ,
    //M1/M2手工-联系人模板
    @ApiModelProperty("8657856")
    SG_LXR,
    //手工-还款通路提醒
    @ApiModelProperty("6745")
    SG_HK_TL,
    //手工-代偿还款通路提醒
    @ApiModelProperty("55634563")
    SG_DC_HK,

}
