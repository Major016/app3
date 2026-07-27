package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * CustType
 * @author Created by chengyuanbo on 2020/3/16.
 * 客户类型(1-主贷人 2-共贷人 3-公司担保 4-银行担保 5-特殊关联人 6-紧急联系人)
 */
public enum CustType implements EnumMessage {
    //正常
    @ApiModelProperty("主贷人")
    MAIN,
    @ApiModelProperty("共贷人")
    SHARE,
    @ApiModelProperty("公司担保人")
    COMPANY_GUARANTEE,
    @ApiModelProperty("银行担保人")
    BANK_GUARANTEE,
    @ApiModelProperty("特殊关联人")
    SPECIAL_PERSON,
    @ApiModelProperty("紧急联系人")
    URGENT_CONTACT,
    UNKNOWN {
        @Override
        public String getMessageKey(Enum<?> e) {
            return "common.unknown";
        }
    }


}
