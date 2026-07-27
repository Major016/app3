package cn.caijiajia.aresplus.dto.model;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;

@Data
public class AiAssistStrategyModel {

    @NotNull(message = "策略名称为空")
    @Length(max = 20, message = "策略名称最多20个字符")
    @ApiModelProperty("策略名称")
    private String name;

    @NotNull(message = "模版名字为空")
    @ApiModelProperty("模版名字")
    private String templateName;

    @NotNull(message = "模版code为空")
    @ApiModelProperty("模版code")
    private String templateCode;

    @NotNull(message = "号码类型为空")
    @ApiModelProperty("号码类型")
    private String phoneType;

    @NotNull(message = "模式为空")
    @ApiModelProperty("模式:MANUAL:手动,STRATEGY:策略")
    private String mode;

    @NotNull(message = "策略code为空")
    @ApiModelProperty("策略code")
    private String hengineCode;

    @NotNull(message = "拨打模式为空")
    @ApiModelProperty("拨打模式:STAT:立即,TMG:定时")
    private String callMode;

    @NotNull(message = "状态为空")
    @ApiModelProperty("状态:ENABLE:开启,DISABLE:停用")
    private String status;


}
