package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

@Data
public class BatchManualDeductRequest {

    @ApiModelProperty("扣款流水号")
    private String bizSerial;

    @ApiModelProperty("订单列表")
    private List<String> orderNoList;

    @ApiModelProperty("经办id")
    private String operatorId;
}
