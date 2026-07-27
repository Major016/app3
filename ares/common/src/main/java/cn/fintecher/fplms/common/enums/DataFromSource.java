package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;


/**
 * DataFromSource
 * @Author: chengyuanbo
 * @Date: 2020-02-214 10:36
 * @Description: 案件数据来源
 */
public enum DataFromSource implements EnumMessage {

    @ApiModelProperty("API接口")
    API,
    @ApiModelProperty("Excel导入")
    EXCEL

}
