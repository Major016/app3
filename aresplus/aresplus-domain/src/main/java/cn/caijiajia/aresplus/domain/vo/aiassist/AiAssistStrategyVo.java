package cn.caijiajia.aresplus.domain.vo.aiassist;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AiAssistStrategyVo{

    @ApiModelProperty("id")
    private Long id;

    @ApiModelProperty("策略名称")
    private String name;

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

    @ApiModelProperty("定时拨打时间")
    private String callTime;

    @ApiModelProperty("备注")
    private String remark;


}
