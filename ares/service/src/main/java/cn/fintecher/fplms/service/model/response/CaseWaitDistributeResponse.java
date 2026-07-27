package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/**
 * @Author: qijigui
 * @Date: 2018-09-30 14:39
 * @Description: 案件管理 待分配列表查询返回类
 */
@Data
public class CaseWaitDistributeResponse extends CaseInfoResponse {

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty("批次号")
    private String batchNumber;

    @ApiModelProperty("佣金比例")
    private BigDecimal commissionRate;

}
