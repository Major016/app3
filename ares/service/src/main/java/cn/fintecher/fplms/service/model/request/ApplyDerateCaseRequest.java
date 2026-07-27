package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: SunHao
 * @Description: 减免申请Request
 * @Date 2018/10/11
 */
@Data
public class ApplyDerateCaseRequest extends CaseApplyRecordCommonRequest{

    @ApiModelProperty(value = "申请减免金额")
    private BigDecimal derateAmount;

    @ApiModelProperty(value = "文件ids")
    private String fileIds;

}
