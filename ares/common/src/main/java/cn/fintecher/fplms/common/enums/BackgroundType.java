package cn.fintecher.fplms.common.enums;

import io.swagger.annotations.ApiModelProperty;

/**
 * 后台任务类型
 * @Author: jian.li
 * @Description: 后台任务类型
 * @Date 2019/1/18
 */
public enum BackgroundType implements EnumMessage {
    //EXCEL案件导入
    @ApiModelProperty(value = "EXCEL案件导入")
    IMPORT_EXCEL,

    @ApiModelProperty(value = "API案件信息更新")
    API_CASE_UPDATE,

    @ApiModelProperty(value = "API案件金额更新")
    API_AMOUNT_UPDATE,

    @ApiModelProperty(value = "案件确认")
    CONFIRM_CASE,

    @ApiModelProperty(value = "案件附件批量上传")
    CASE_FILE_UPLOAD
}
