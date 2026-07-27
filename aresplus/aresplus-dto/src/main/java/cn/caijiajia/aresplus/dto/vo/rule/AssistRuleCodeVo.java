package cn.caijiajia.aresplus.dto.vo.rule;

import cn.caijiajia.aresplus.dto.common.DictDTO;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

/**
 * 协催规则码
 *
 * @author shijianpeng
 */
@ApiModel("协催规则码")
@Data
public class AssistRuleCodeVo implements Serializable {
    private static final long serialVersionUID = -6327360617824433680L;
    @ApiModelProperty("id")
    private Long id;
    @ApiModelProperty("协催代码")
    private String ruleCode;
    @ApiModelProperty("协催码名称")
    private String ruleName;
    @ApiModelProperty("资源填充方式:NUM_AVG_NOSTOCK_RANDOM_SNAKE-户数均分（不考虑存量）")
    private String distributionMode;
    @ApiModelProperty("资源填充方式描述:NUM_AVG_NOSTOCK_RANDOM_SNAKE-户数均分（不考虑存量）")
    private String distributionModeDesc;
    @ApiModelProperty("金额维度:TOTAL_AMOUNT-欠款总金额,OVERDUE_AMOUNT-逾期金额,TOTAL_UNPAID_PRINCIPAL-欠款总本金")
    private String amountType;
    @ApiModelProperty("金额维度描述:TOTAL_AMOUNT-欠款总金额,OVERDUE_AMOUNT-逾期金额,TOTAL_UNPAID_PRINCIPAL-欠款总本金")
    private String amountTypeDesc;
    @ApiModelProperty("协催天数")
    private Integer expireDay;
    @ApiModelProperty("机构类型:TEL-电催,OUTER-委外,AI-AI,MEDIATION-调解")
    private List<DictDTO> ruleCategories;

    @ApiModelProperty("人员类型:常量personnelType")
    private List<DictDTO> userTypes;

    @ApiModelProperty("排班类型:SCHEDULING_ONLY-仅限排班、SCHEDULING_INCLUDE-包含排班、NO_LIMIT-不设限")
    private String schedulingType;
    @ApiModelProperty("排班类型描述:SCHEDULING_ONLY-仅限排班、SCHEDULING_INCLUDE-包含排班、NO_LIMIT-不设限")
    private String schedulingTypeDesc;
    @ApiModelProperty("规则码状态：ENABLED-启用,DISABLED-停用")
    private String status;
    @ApiModelProperty("规则码状态描述：ENABLED-启用,DISABLED-停用")
    private String statusDesc;
    @ApiModelProperty("描述")
    private String description;
    @ApiModelProperty("更新人")
    private String updatedBy;
    @ApiModelProperty("更新时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;
}
