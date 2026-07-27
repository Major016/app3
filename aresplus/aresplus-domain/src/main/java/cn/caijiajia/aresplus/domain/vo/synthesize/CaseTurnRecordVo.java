package cn.caijiajia.aresplus.domain.vo.synthesize;

import com.alibaba.fastjson.annotation.JSONField;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CaseTurnRecordVo {

    private Long id;

    @ApiModelProperty(notes = "uid")
    private String uid;

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty(notes = "分案类型")
    private String turnType;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;

    @ApiModelProperty("当前催收员姓名")
    private String currentCollectorName;

    @ApiModelProperty("当前催收员Id")
    private Long currentCollectorId;

    @ApiModelProperty(notes = "客户姓名")
    private String personalName;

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

    @ApiModelProperty("转入时间")
    private Date caseTurnTime;

    @ApiModelProperty("修改时间")
    private Date updatedAt;

    @ApiModelProperty("创建时间")
    private Date createdAt;
}
