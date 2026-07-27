package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.DistributionMode;
import cn.fintecher.fplms.common.enums.RuleCategory;
import cn.fintecher.fplms.common.enums.TurnProperty;
import cn.fintecher.fplms.entity.domain.RuleCode;
import cn.fintecher.fplms.service.model.ManualCaseNumberModel;
import cn.fintecher.fplms.service.model.response.HandleResponse;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

/**  手动分案 参数
 * @Author: chenyuhu
 * @Date: 2021/7/20 16:45
 * @Description:
 */
@Data
public class ManualAllotCaseRequest {


    @ApiModelProperty(notes = "资源填充方式")
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "分配属性")
    private TurnProperty turnProperty;

    @ApiModelProperty(notes = "规则码ID")
    private Long ruleId;

    @ApiModelProperty(notes = "需要转派的客户号")
    @NotEmpty(message = "请选择需要分配的案件")
    private List<String> caseNumbers;

    @ApiModelProperty(notes = "需要转派的客户信息")
    private List<ManualCaseNumberModel> allotCases;

    @ApiModelProperty("经办")
    private Set<HandleResponse> handleResponses;

    @ApiModelProperty("是否全量数据 是true|否false 默认false")
    private Boolean isFullData = false;

    @ApiModelProperty("电催案件查询Request")
    private TelAllCasePoolRequestBaseBase telAllCasePoolRequestBaseBase;

    @ApiModelProperty("委外团队案件查询Request")
    private OutSourceCasePoolRequest outSourceCasePoolRequest;

    @ApiModelProperty("文件上传标志，1 上传excel  0 手动")
    private Integer excelFlag;

    @ApiModelProperty("协催分配-协催天数")
    private Integer assistDays;

    @ApiModelProperty("规则码信息")
    private RuleCode ruleCode;

    @ApiModelProperty("文件ID")
    private String fileId;

    @ApiModelProperty("上传分配-返回案件数量")
    private Integer caseSum;

    @ApiModelProperty("上传分配-返回案件的逾期总金额")
    private BigDecimal overdueAmountSum;

    @ApiModelProperty("上传分配-错误信息")
    private String errorMsg;

    @ApiModelProperty("催收方式")
    private RuleCategory ruleCategory;

    @ApiModelProperty("分配金额类型")
    private String amountType;

    @ApiModelProperty("是否指定案件客户分配：YES-是，NO-否")
    private String customAllot;
}
