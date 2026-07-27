package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @Author: chengyuanbo
 * @Description: 电催案件转派request
 * @Date 2020/12/19
 */
@Data
public class QueueTransferCaseRequest extends TransferCaseRequest {

    @ApiModelProperty("查询条件")
    private QueueCasesRequest queueCasesRequest;
}
