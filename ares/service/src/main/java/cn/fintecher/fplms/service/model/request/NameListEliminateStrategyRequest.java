package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EliminateStrategyType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/26 9:58
 */
@Data
public class NameListEliminateStrategyRequest {

    @ApiModelProperty("主键")
    private Long id;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty(notes = "客户号")
    @NotNull
    private String customerNo;

    @ApiModelProperty("策略类型")
    @NotNull
    private EliminateStrategyType strategyType;

    @ApiModelProperty("剔除渠道规则json")
    @NotNull
    private String channelJson;

    @ApiModelProperty("剔除原因")
    @NotNull
    private String remark;

    @ApiModelProperty("策略状态")
    @NotNull
    private CommonState strategyState;

}
