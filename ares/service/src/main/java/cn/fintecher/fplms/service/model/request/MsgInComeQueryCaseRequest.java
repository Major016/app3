package cn.fintecher.fplms.service.model.request;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
@Data
public class MsgInComeQueryCaseRequest {
    @ApiModelProperty(value = "客户号")
    private String caseNumber;
}
