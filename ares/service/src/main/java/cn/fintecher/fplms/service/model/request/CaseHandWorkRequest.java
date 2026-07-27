package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CaseHandWorkRequest {
    @ApiModelProperty("分案ID")
    private Long caseInfoRecordId;
    @ApiModelProperty("客户号")
    private String caseNumber;
    @ApiModelProperty("案件手工标识")
    private String handworkCode;
}
