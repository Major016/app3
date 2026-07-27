package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ManualDistributeCaseRequest extends TransferCaseRequest {


    @ApiModelProperty("是否全量数据 是true|否false 默认false")
    private Boolean isFullData = false;

    @ApiModelProperty("全量数据搜索条件")
    private CaseBaseSearchRequest caseSearchRequest;
}
