package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.ApplyStatus;
import cn.fintecher.fplms.common.enums.CommonState;
import cn.fintecher.fplms.common.enums.EntityType;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.Date;

/**
 * @Author yuanbo.cheng
 * @Description
 * @Date 2020/11/18 10:11
 */
@Data
public class EntityIdStrategyConfigResponse {

    private Long id;

    @ApiModelProperty("创建时间")
    private Date createTime;

    @ApiModelProperty("创建人Id")
    private Long operatorId;

    @ApiModelProperty("创建人姓名")
    private String operatorRealName;

    @ApiModelProperty("创建人姓名")
    private String operatorCode;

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

    @ApiModelProperty("审批状态:PENDING,表示待审批;PASS,表示审批通过;REJECT,表示审批拒绝")
    private ApplyStatus applyStatus;

    @ApiModelProperty("策略状态：ENABLED,表示启用；DISABLED,表示停用;")
    private CommonState commonState;

    @ApiModelProperty("策略注记")
    private String strategyNotes;

    @ApiModelProperty("公式JSON")
    private String formulaJson;

    @ApiModelProperty("编辑人id")
    private Long modifyOperatorId;

    @ApiModelProperty("编辑人姓名")
    private String modifyOperatorRealName;

    @ApiModelProperty("编辑人代号")
    private String modifyOperatorCode;

    @ApiModelProperty("编辑时间")
    private Date timeModified;

    @ApiModelProperty("最近一次运行时间")
    private Date latelyDatetime;

    @ApiModelProperty("审批人id")
    private Long approvalId;

    @ApiModelProperty("审批人姓名")
    private String approvalRealName;

    @ApiModelProperty("审批人代号")
    private String approvalCode;

    @ApiModelProperty("审批时间")
    private Date approvalTime;
}
