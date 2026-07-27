package cn.fintecher.fplms.service.dto;

import cn.fintecher.fplms.common.enums.ApplyCategory;
import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.entity.domain.OutSourceBatchRecordTemp;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.util.Date;
import java.util.List;

/**
 * @author duanchengmin
 * @version 1.0
 * @date 2023/5/22 17:22
 */
@Data
public class PlcCaseApplyRecordDto {

    @ApiModelProperty("申请号")
    private String applyNo;

    @ApiModelProperty("申请人姓名")
    private String applyRealName;

    @ApiModelProperty("申请时间")
    private String applyTime;

    @ApiModelProperty("原因")
    private String applyDescription;

    @ApiModelProperty("工作手机账号")
    private String mobileAccount;

    @ApiModelProperty("操作类型")
    private String type;

}
