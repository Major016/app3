package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.TurnType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * Created by liang on 2020/11/28.
 */
@Data
public class CaseHistoryTrackQueryResponse {

    private Long id;

    @ApiModelProperty("分案时间")
    private Date caseTurnTime;

    @ApiModelProperty("分案类型")
    private TurnType turnType;

    @ApiModelProperty("分案原因")
    private String distributeReason;

    @ApiModelProperty("客群id")
    private String customersId;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("渠道")
    private RuleCategory ruleCategory;

    @ApiModelProperty("当前经办姓名")
    private String currentCollectorName;

    @ApiModelProperty("当前经办代号")
    private String currentCollectorCode;

    @ApiModelProperty("分案时总余额")
    private BigDecimal caseMoney;

    @ApiModelProperty("引起重分的CT/AT")
    private String reDistributeCtAt;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    private String operatorCode;
}
