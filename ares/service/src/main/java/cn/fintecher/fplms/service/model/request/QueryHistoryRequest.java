package cn.fintecher.fplms.service.model.request;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

@Data
public class QueryHistoryRequest {

    @ApiModelProperty("Uid")
    private String uid;

    @ApiModelProperty("查询起始时间")
    private Date startDate;

    @ApiModelProperty("查询截止时间")
    private Date endDate;

    @ApiModelProperty("查询分页条数")
    private Integer pages;

    @ApiModelProperty("查询分页页数")
    private Integer pageNo;

    @ApiModelProperty("类别")
    private String type;

    @ApiModelProperty("联络人")
    private String contactPersonName;

    @ApiModelProperty("处理")
    private String handle;

    @ApiModelProperty("结果")
    private String operationResultDesc;

    @ApiModelProperty("作业人员")
    private String nickName;
}
