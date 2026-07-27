package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.entity.domain.QueueSignHistory;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Description 审批详情信息response
 * @Date 2020/11/27 13:39
 **/
@Data
public class CaseQueueMessageResponse {

    private Long id;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty(notes = "队列类型")
    @NotNull(message = "{caseQueue.ruleCategory.is.required}")
    private RuleCategory ruleCategory;

    @ApiModelProperty(notes = "审批状态")
    private ApplyStatus queueStatus;

    @ApiModelProperty(notes = "启用状态")
    private CommonState status;

    @ApiModelProperty(notes = "转手标识")
    private ChangeHandType changeHandType;

    @ApiModelProperty(notes = "锁定到期日期")
    private LockEndDate lockEndDate;

    @ApiModelProperty(notes = "到期日期")
    private Date expireDate;

    @ApiModelProperty(notes = "申请人代号")
    private String agentCode;

    @ApiModelProperty("锁定月")
    private Integer expireMonth;

    @ApiModelProperty("锁定日")
    private Integer expireDay;

    @ApiModelProperty(notes = "分配模式")
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "配平方式")
    private BalanceWay balanceWay;

    @ApiModelProperty(notes = "配平维度")
    private BalanceDimension balanceDimension;

    @ApiModelProperty(notes = "非延滞账户是否参与配平")
    private State state;

    @ApiModelProperty(notes = "分案日期策略")
    private Long divisionStrategyId;

    @ApiModelProperty(notes = "策略名称")
    private String strategyName;

    @ApiModelProperty(notes = "当前队列注记")
    private String queueRemark;

    @ApiModelProperty(notes = "队列注记历史")
    List<QueueSignHistory> signHistoryList;
}
