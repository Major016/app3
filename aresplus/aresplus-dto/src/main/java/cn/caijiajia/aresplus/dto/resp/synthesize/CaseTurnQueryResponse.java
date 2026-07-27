package cn.caijiajia.aresplus.dto.resp.synthesize;

import cn.caijiajia.aresplus.dto.common.PageRequest;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CaseTurnQueryResponse extends PageRequest {

    private static final long serialVersionUID = 2051366182449751212L;

    @ApiModelProperty(notes = "id")
    private Long id;

    @ApiModelProperty(notes = "客户号")
    private String caseNumber;

    @ApiModelProperty(notes = "uid")
    private String uid;

    @ApiModelProperty(notes = "客户姓名")
    private String personalName;

    @ApiModelProperty(notes = "流转类型")
    private String turnGoal;

    @ApiModelProperty(notes = "流转方式")
    private String turnType;

    @ApiModelProperty(notes = "当前规则码")
    private String ruleCode;


    @ApiModelProperty("案件属性： MAJOR主催；ASSIST 协催")
    private String turnProperty;


    @ApiModelProperty(notes = "操作时间")
    private Date caseTurnTime;

    @ApiModelProperty(notes = "留案到期日")
    private Date leaveDueDate;


    @ApiModelProperty(notes = "身份证号码")
    private String idCard;

    @ApiModelProperty(notes = "逾期阶段")
    private Integer overduePeriod;

    @ApiModelProperty(notes = "案件类型")
    private String turnSource;


    @ApiModelProperty("催收员姓名")
    private String lastCollectorName;

    @ApiModelProperty("催收员Id")
    private Long lastCollectorId;

    @ApiModelProperty("催收员姓名")
    private String currentCollectorName;

    @ApiModelProperty("催收员Id")
    private Long currentCollectorId;

    @ApiModelProperty("操作人姓名")
    private String operatorRealName;

    @ApiModelProperty("机构")
    private String deptName;

}
