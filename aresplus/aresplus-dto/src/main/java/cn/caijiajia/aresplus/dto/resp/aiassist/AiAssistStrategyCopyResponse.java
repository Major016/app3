package cn.caijiajia.aresplus.dto.resp.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiAssistStrategyCopyResponse {



    @ApiModelProperty("模版名字")
    private String templateName;

    @ApiModelProperty("模版code")
    private String templateCode;

    @ApiModelProperty("号码类型")
    private String phoneType;

    @ApiModelProperty("模式:MANUAL:手动,STRATEGY:策略")
    private String mode;

    @ApiModelProperty("策略code")
    private String hengineCode;

    @ApiModelProperty("拨打模式:STAT:立即,TMG:定时")
    private String callMode;

    @ApiModelProperty("状态:ENABLE:开启,DISABLE:停用")
    private String status;

    @ApiModelProperty("备注")
    private String remark;

    @ApiModelProperty("定时拨打时间")
    private String callTime;

}
