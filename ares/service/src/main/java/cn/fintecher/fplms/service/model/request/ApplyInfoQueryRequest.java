package cn.fintecher.fplms.service.model.request;


import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class ApplyInfoQueryRequest {

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("还款结果")
    private String repayStatus;

    @ApiModelProperty("起始时间")
    private Date startTime;

    @ApiModelProperty("结束时间")
    private Date endTime;

    @ApiModelProperty("页数")
    private String page;

    @ApiModelProperty("页面大小")
    private String size;

    @ApiModelProperty("还款申请流水号")
    private String repayApplyNo;

}
