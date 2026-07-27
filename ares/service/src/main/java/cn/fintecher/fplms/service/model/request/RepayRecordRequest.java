package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class RepayRecordRequest {


    @ApiModelProperty("用户编号")
    private String userId;

    @ApiModelProperty("个人编号或企业编号")
    private String personalNo;

    @ApiModelProperty("产品编号")
    private String productNo;

    private Integer pageNo;

    private Integer pageSize;
}
