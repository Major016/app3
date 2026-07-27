package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class AiAssistConfigModel {

    @NotNull(message = "队列列表为空")
    @ApiModelProperty("队列列表")
    private String queueCodes;

    @NotNull(message = "并发数为空")
    @ApiModelProperty("并发数")
    private Integer occurs;

    @NotNull(message = "限制小时为空")
    @ApiModelProperty("限制小时")
    private Integer limitHour;

    @NotNull(message = "限制次数为空")
    @ApiModelProperty("限制次数")
    private String limitNum;


    @NotNull(message = "申请起始时间为空")
    @ApiModelProperty("申请起始时间")
    private String applyStartTime;

    @NotNull(message = "申请截止时间为空")
    @ApiModelProperty("申请截止时间")
    private String applyEndTime;




    @NotNull(message = "模式为空")
    @ApiModelProperty("模式:MANUAL:手动,STRATEGY:策略")
    private String mode;

    @NotNull(message = "状态为空")
    @ApiModelProperty("状态:ENABLE:开启,DISABLE:停用")
    private String status;

    @ApiModelProperty("手工选案策略列表")
    private List<Long> manuals;

    @ApiModelProperty("策略选案策略列表")
    private List<Long> strategys;




}
