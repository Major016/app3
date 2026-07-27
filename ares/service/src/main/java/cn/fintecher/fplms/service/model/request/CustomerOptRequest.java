package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: chenyuhu
 * @Date: 2021/9/14 17:24
 * @Description:
 */
@Data
public class CustomerOptRequest {

    @ApiModelProperty("客户号")
    private String caseNumber;

    @ApiModelProperty("批次号")
    private String batchNo;
}
