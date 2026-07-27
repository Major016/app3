package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.Set;

/**
 * @Auther: xiaqun
 * @Description: 诉讼案件转派request
 * @Date: 15:13 2021/2/26
 */
@Data
public class LegalTransferCaseRequest {

    @ApiModelProperty(notes = "分配模式")
    @NotNull
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "配平方式")
    @NotNull
    private BalanceWay balanceWay;

    @ApiModelProperty(notes = "配平维度")
    @NotNull
    private BalanceDimension balanceDimension;

    @ApiModelProperty(notes = "非延滞账户是否参与配平")
    @NotNull
    private State state;

    @ApiModelProperty(notes = "转手标识")
    @NotNull
    private ChangeHandType changeHandType;

    @ApiModelProperty(notes = "队列id")
    @NotNull
    private Long queueId;

    @ApiModelProperty(notes = "锁定到期日期")
    private LockEndDate lockEndDate;

    @ApiModelProperty(notes = "需要转派的案件id")
    @NotEmpty
    private List<Long> caseIds;

    @ApiModelProperty("经办")
    @NotEmpty(message = "经办不能为空")
    private Set<HandleAddRequest> handleSet;

    @ApiModelProperty("是否全量数据 是true|否false 默认false")
    private Boolean isFullData = false;

    @ApiModelProperty("查询条件")
    private LegalTeamCasePoolRequestBase legalTeamCasePoolRequest;
}
