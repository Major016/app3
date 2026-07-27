package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: xuanchenxiang
 * @Date: 2018-09-04 10:45
 * @Description:
 */
@Data
public class ManualDeductRequest {

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("uid")
    private String uid;
}
