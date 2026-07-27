package cn.fintecher.fplms.service.model.response;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.util.Date;
import java.util.List;

/**
 * @author kounn
 * @date 2021/9/29
 * @Description
 */
@Data
public class PlcMultiCallInfoResponse {

    @ApiModelProperty(value = "业务流水号")
    private String businessNo;

    @ApiModelProperty(value = "任务id")
    private String campaignId;



    @ApiModelProperty(value = "话务供应商")
    private String telService;


    @ApiModelProperty(value = "操作人id")
    private Long operatorId;



    @ApiModelProperty(value = "并发数")
    private Integer concurrent;

    @ApiModelProperty(value = "通话状态")
    private String status;


    @ApiModelProperty(value = "创建时间")
    private Date createdAt;

    @ApiModelProperty(value = "修改时间")
    private Date updatedAt;

    @ApiModelProperty(value = "是否跨天")
    private Boolean  isCrossDay;

    @ApiModelProperty(value = "线路类型")
    private String circuitType;

    private List<PlcMultiCallStatusResponse> plcMultiCallStatusList;



}
