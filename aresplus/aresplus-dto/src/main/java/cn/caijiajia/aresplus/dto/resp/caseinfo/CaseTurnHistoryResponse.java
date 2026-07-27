package cn.caijiajia.aresplus.dto.resp.caseinfo;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

@Data
public class CaseTurnHistoryResponse {

    private Long id;

    @ApiModelProperty(notes = "案件ID")
    private Long caseId;

    @ApiModelProperty(notes = "账户号")
    private String caseNumber;

    @ApiModelProperty("分案原因")
    private String distributeReason;

    @ApiModelProperty(notes = "分案类型")
    private String turnType;

    @ApiModelProperty(notes = "分案时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date caseTurnTime;

    @ApiModelProperty("客群id")
    private String customersId;

    @ApiModelProperty(notes = "渠道")
    private String ruleCategory;

    @ApiModelProperty(value = "重组原因")
    private String recombinationReason;

    @ApiModelProperty("客群代码")
    private String customersCode;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("当前催收员姓名")
    private String currentCollectorName;

    @ApiModelProperty("当前催收员Id")
    private Long currentCollectorId;

    @ApiModelProperty("当前经办代号")
    private String currentCollectorCode;

    @ApiModelProperty("分案时总余额")
    private BigDecimal caseMoney;

    @ApiModelProperty("实体账户数")
    private Integer entityAccountNum;

    @ApiModelProperty("客户号")
    private String personalNo;

    @ApiModelProperty(notes = "客户姓名")
    private String personalName;

    @ApiModelProperty(notes = "身份证号码")
    private String idCard;

    @ApiModelProperty(value = "客户手机号")
    private String mobileNo;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty(notes = "留案到期日")
    @JSONField(format = "yyyy-MM-dd")
    private Date leaveDueDate;

    @ApiModelProperty("案件属性")
    private String turnProperty;

    @ApiModelProperty(value = "当前分配部门名称")
    private String deptName;
    @ApiModelProperty("规则码Code")
    private String ruleCode;
    @ApiModelProperty(notes = "流转类型")
    private String turnGoal;

    @ApiModelProperty("修改时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    @JSONField(format = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;
}
