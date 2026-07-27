package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/**
 * @Author: chengyuanbo
 * @Description: 电催案件转派统计request
 * @Date 2020/12/19
 */
@Data
public class TransferCaseAmountRequest {

    @ApiModelProperty(notes = "需要转派的案件id")
    private List<Long> caseIds;

    @ApiModelProperty("是否全量数据 是true|否false 默认false")
    private Boolean isFullData = false;

    @ApiModelProperty("查询条件")
    private TelTeamCasePoolRequestBaseBase telTeamCasePoolRequest;
}
