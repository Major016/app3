package cn.fintecher.fplms.service.model.request;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.service.model.response.RuleCodeAlgorithmDTO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.hibernate.validator.constraints.Length;

import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

/**
 * @Description 规则码批量更新
 * @Date 2021/05/28 14:54
 **/

@Data
public class RuleCodeBatchUpdateRequest {

    @ApiModelProperty(notes = "规则码id集合")
    private List<Long> ids;

    @ApiModelProperty("催收资源情况日期")
    @JSONField(format = "yyyy-MM-dd")
    private Date emptyTheDate;

    @ApiModelProperty(notes = "催收方式")
    @NotNull(message = "{ruleCode.ruleCategory.is.required}")
    private RuleCategory ruleCategory;

    @ApiModelProperty(notes = "启用状态")
    private CommonState status;

    @ApiModelProperty(notes = "计算留存天数")
    private LockEndDate lockEndDate;

    @ApiModelProperty(notes = "到期日期")
    private Date expireDate;

    @ApiModelProperty("锁定月")
    private Integer expireMonth;

    @ApiModelProperty("锁定日")
    private Integer expireDay;

    @ApiModelProperty(notes = "资源填充方式")
    private DistributionMode distributionMode;

    @ApiModelProperty(notes = "规则码描述")
    private String ruleRemark;

    @ApiModelProperty(notes = "委外方式")
    private OutSourceWay outSourceWay;

    @ApiModelProperty(notes = "注水算法维度，欠款总金额:TOTAL_UNPAID_AMOUNT; 逾期总金额:TOTAL_OVERDUE_AMOUNT; 欠款总本金:TOTAL_UNPAID_PRINCIPAL")
    private InjectionType injectionType;

    @ApiModelProperty(notes = "委外公司id")
    private Long outCompanyId;

    @ApiModelProperty(notes = "批次手别")
    private String handLevel;

    @ApiModelProperty(notes = "委外到期日期")
    private String entrustEndDate;

    @ApiModelProperty(notes = "外包公司机构id")
    private Long deptId;

    @ApiModelProperty(notes = "清空催收资源相关数据")
    private String clearEmptyData;

    @ApiModelProperty(notes = "催收资源清空方式")
    private EmptyType emptyType;

    @ApiModelProperty("几月几号中的几号")
    private Integer dateNumber;

    @ApiModelProperty("月度累计分案金额清空：TRUE or FALSE")
    private Boolean middleMonthClear;

    @ApiModelProperty(notes = "ai供应商code")
    private String aiSupplierCode;

    @ApiModelProperty(notes = "ai转人工阈值")
    private Long aiTransferManualLimit;

    @ApiModelProperty(notes = "承诺还款留存天数")
    private Integer ptpRetainedDays;

    @ApiModelProperty("规则码案件分配模式，默认算法预分配")
    private String codeDistributeType;

    @ApiModelProperty("规则码案件分配模式，默认算法预分配")
    private String codeDistributeParam;

    @ApiModelProperty("是否配置了算法")
    private Boolean algorithmFlag = false;

    @ApiModelProperty("算法配置")
    private RuleCodeAlgorithmDTO algorithm;
}
