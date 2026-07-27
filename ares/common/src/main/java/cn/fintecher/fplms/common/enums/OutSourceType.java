package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * @Author: qijigui
 * @Date: 2018-09-20 10:20
 * @Description: 委外方机构类型
 */
public enum OutSourceType implements EnumMessage {
//金融机构
    @ApiModelProperty("金融机构")
    FINANCIAL,
    @ApiModelProperty("担保公司")
    BONDING_COMPANY,
    @ApiModelProperty("贷款公司")
    LOAN_COMPANY,
    @ApiModelProperty("保险公司")
    INSURANCE_COMPANY,
    @ApiModelProperty("律所")
    LAW_OFFICE,
    @ApiModelProperty("资产公司")
    ASSET_COMPANY,
    @ApiModelProperty("其他")
    OTHER

}
