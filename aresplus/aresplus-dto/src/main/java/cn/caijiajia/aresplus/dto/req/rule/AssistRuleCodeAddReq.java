package cn.caijiajia.aresplus.dto.req.rule;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 协催规则码列表新增请求
 *
 * @author shijianpeng
 */
@ApiModel("协催规则码列表新增请求")
@Data
public class AssistRuleCodeAddReq implements Serializable {
    private static final long serialVersionUID = 8181290195457353103L;
    @ApiModelProperty("协催代码")
    @NotBlank
    private String ruleCode;
    @ApiModelProperty("协催码名称")
    @NotBlank
    private String ruleName;
    @ApiModelProperty("资源填充方式:NUM_AVG_NOSTOCK_RANDOM_SNAKE-户数均分（不考虑存量）")
    @NotBlank
    private String distributionMode;
    @ApiModelProperty("金额维度:TOTAL_AMOUNT-欠款总金额,OVERDUE_AMOUNT-逾期金额,TOTAL_UNPAID_PRINCIPAL-欠款总本金")
    @NotBlank
    private String amountType;
    @ApiModelProperty("协催天数")
    @NotNull
    @Min(1)
    private Integer expireDay;

    @ApiModelProperty("机构类型:TEL-电催,OUTER-委外,AI-AI,MEDIATION-调解")
    @NotEmpty
    private List<DictDTO> ruleCategories;

    @ApiModelProperty("人员类型:常量personnelType")
    @NotEmpty
    private List<DictDTO> userTypes;
    @ApiModelProperty("排班类型:SCHEDULING_ONLY-仅限排班、SCHEDULING_INCLUDE-包含排班、NO_LIMIT-不设限")
    @NotBlank
    private String schedulingType;
    @ApiModelProperty("规则码状态：ENABLED-启用,DISABLED-停用")
    @NotBlank
    private String status;
    @ApiModelProperty("描述")
    private String description;

    @ApiModelProperty("当前登录用户")
    private BaseUserModel userModel;
}
