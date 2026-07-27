package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EntityType;
import cn.fintecher.fplms.common.enums.OperateType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 10:11
 */
@Data
public class EntityIdStrategyConfigLogResponse {

    private Long id;

    @ApiModelProperty("操作时间")
    private Date timeCreated;

    @ApiModelProperty("操作人Id")
    private Long operatorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("操作人代号")
    private String operatorCode;

    @ApiModelProperty("实体ID策略id")
    private Long strategyId;

    @ApiModelProperty("变更类型")
    private OperateType operateType;

    @ApiModelProperty("审批状态")
    private ApplyStatus applyStatus;

    @ApiModelProperty("策略状态：ENABLED,表示启用；DISABLED,表示停用;")
    private CommonState commonState;

    @ApiModelProperty("策略名称")
    private String strategyName;

    @ApiModelProperty("优先级")
    private String priorityNo;

    @ApiModelProperty("实体类型:A,C,X")
    private EntityType entityType;

    @ApiModelProperty("实体编码")
    private String entityCode;

    @ApiModelProperty("实体编码含义")
    private String entityCodeMeaning;

    @ApiModelProperty("策略注记")
    private String strategyNotes;

    @ApiModelProperty("公式JSON")
    private String formulaJson;

    @ApiModelProperty("审批人id")
    private Long approvalId;

    @ApiModelProperty("审批人姓名")
    private String approvalRealName;

    @ApiModelProperty("审批人代号")
    private String approvalCode;

    @ApiModelProperty("审批时间")
    private Date approvalTime;

    @ApiModelProperty(value = "申请ID")
    private Long applyId;
}
