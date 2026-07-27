package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Auther: xiaqun
 * @Description: 单笔调整请求参数
 * @Date: 10:52 上午 2020/11/21
 */

@Data
public class CaseTypeSingleAdjustmentRequest {
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户ID")
    private String personalId;

    @ApiModelProperty(value = "客户名称")
    private String customerName;

    @ApiModelProperty(value = "案件类型ID")
    private Long typeId;

    @ApiModelProperty(value = "案件类型名称")
    private String typeName;

    @ApiModelProperty(value = "调整注记")
    private String note;
}
