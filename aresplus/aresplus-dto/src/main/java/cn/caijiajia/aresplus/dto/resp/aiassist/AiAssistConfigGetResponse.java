package cn.caijiajia.aresplus.dto.resp.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAssistConfigGetResponse {

    @ApiModelProperty("队列列表")
    private String queueCodes;

    @ApiModelProperty("并发数")
    private Integer occurs;

    @ApiModelProperty("限制小时")
    private Integer limitHour;

    @ApiModelProperty("限制次数")
    private Integer limitNum;


    @ApiModelProperty("申请起始时间")
    private String applyStartTime;

    @ApiModelProperty("申请截止时间")
    private String applyEndTime;


    @ApiModelProperty("配置id")
    private Long id;

    @ApiModelProperty("模式:MANUAL:手动,STRATEGY:策略")
    private String mode;

    @ApiModelProperty("状态:ENABLE:开启,DISABLE:停用")
    private String status;

    @ApiModelProperty("手工选案策略列表")
    private List<Map<String,Object>> manuals;

    @ApiModelProperty("策略选案策略列表")
    private List<Map<String,Object>> strategys;
}
