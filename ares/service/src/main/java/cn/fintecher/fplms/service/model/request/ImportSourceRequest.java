package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class ImportSourceRequest extends TransferCaseRequest {

    @ApiModelProperty("类型")
    private String type;
}
