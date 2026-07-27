package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.CaseHaltCategory;
import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.util.Date;

@Data
public class StopPushResponse {

    @Column(columnDefinition = "bigint(20) comment 'null'")
    private Long id;

    @ApiModelProperty(value = "客户号")
    private String caseNumber;

    @ApiModelProperty("停催时间")
    private Date stopCollectionDate;

    @ApiModelProperty(value = "停催类型")
    private CaseHaltCategory caseCollectionCategory;

    @ApiModelProperty(value = "电话号码")
        private String phone;

    @ApiModelProperty(value = "停催原因")
    private String stopCollectionReason;

    @ApiModelProperty("停催到期日期")
    private Date stopExpireDate;

    @ApiModelProperty(value = "停催决策码")
    private String strategyCode;

    @ApiModelProperty(value = "停催规则码")
    private String ruleCode;

    @ApiModelProperty(value = "停催操作人")
    private String stopRealName;

    @ApiModelProperty("解禁时间")
    private Date releaseTime;

    @ApiModelProperty(value = "解禁决策码")
    private String releaseStrategyCode;

    @ApiModelProperty(value = "解禁规则码")
    private String releaseRuleCode;

    @ApiModelProperty(value = "解禁类型 手动解禁，到期自动解禁")
    private String releaseType;

    @ApiModelProperty(value = "解禁操作人")
    private String releaseRealName;


    @ApiModelProperty(value = "停催备注")
    private String stopCollectionNote;

    @ApiModelProperty(value = "解除备注")
    private String removeNote;

}
