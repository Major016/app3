package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件查询案件导出
 * @Date 2019/3/19
 */
@Data
public class CaseSearchExportModel {

    @ApiModelProperty(value = "案件ID")
    private Long caseId;

    @ApiModelProperty(value = "订单编号")
    @ExcelAnno(cellName = "订单编号")
    private String caseNumber;

    @ApiModelProperty("批次号")
    @ExcelAnno(cellName = "批次号")
    private String batchNumber;

    @ApiModelProperty("委托方")
    @ExcelAnno(cellName = "委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    @ExcelAnno(cellName = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "身份证号")
    @ExcelAnno(cellName = "身份证号")
    private String idCard;

    @ApiModelProperty("放款日期")
    @ExcelAnno(cellName = "放款日期")
    private Date loanDate;

    @ApiModelProperty(value = "手机号")
    @ExcelAnno(cellName = "手机号")
    private String mobileNo;

    @ApiModelProperty(notes = "业务团队名称")
    @ExcelAnno(cellName = "业务团队")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    @ExcelAnno(cellName = "贷款银行")
    private String bankName;

    @ApiModelProperty(value = "机构")
    @ExcelAnno(cellName = "机构")
    private String deptName;

    @ApiModelProperty(value = "催收员")
    @ExcelAnno(cellName = "催收员")
    private String collectorName;

    @ApiModelProperty("部门催收剩余天数")
    @ExcelAnno(cellName = "部门催收剩余天数")
    private Integer partCollectionRemainingDays;

    @ApiModelProperty("个人催收剩余天数")
    @ExcelAnno(cellName = "个人催收剩余天数")
    private Integer personalCollectionRemainingDays;

    @ApiModelProperty("留案标识")
    @ExcelAnno(cellName = "留案标识")
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty(value = "留案到期时间")
    @ExcelAnno(cellName = "留案到期时间")
    private Date leaveDueDate;

    @ApiModelProperty("电催协催标识")
    @ExcelAnno(cellName = "电催协催标识")
    private CommonFlag telAssistflag;

    @ApiModelProperty("外访协催标识")
    @ExcelAnno(cellName = "外访协催标识")
    private CommonFlag assistFlag;

    @ApiModelProperty("法务协催标识")
    @ExcelAnno(cellName = "法务协催标识")
    private CommonFlag legalAssistFlag;

    @ApiModelProperty("风险客户标识")
    @ExcelAnno(cellName = "风险客户标识")
    private CommonFlag riskFlag;

    @ApiModelProperty("贷款金额")
    @ExcelAnno(cellName = "贷款金额")
    private BigDecimal loanAmount;

    @ApiModelProperty("贷款期数")
    @ExcelAnno(cellName = "贷款期数")
    private Integer loanPeriod;

    @ApiModelProperty(notes = "逾期阶段")
    @ExcelAnno(cellName = "逾期阶段")
    private String overdueStage;

    @ApiModelProperty(value = "逾期天数")
    @ExcelAnno(cellName = "逾期天数")
    private Integer overdueDays;

    @ApiModelProperty(value = "催收总金额")
    @ExcelAnno(cellName = "催收总金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty(value = "业务承接地")
    @ExcelAnno(cellName = "业务承接地")
    private String businessAddress;

    @ApiModelProperty(value = "上牌地")
    @ExcelAnno(cellName = "上牌地")
    private String boardAddress;

    @ApiModelProperty(value = "车牌号")
    @ExcelAnno(cellName = "车牌号")
    private String carNo;

    @ApiModelProperty(value = "gps个数")
    @ExcelAnno(cellName = "gps个数")
    private Integer gpsAmount;

    @ApiModelProperty(value = "案件流入时间")
    @ExcelAnno(cellName = "案件流入时间")
    private Date followInTime;

    @ApiModelProperty(notes = "案件来源")
    @ExcelAnno(cellName = "案件来源")
    private DataFromSource dataFromSource;

    @ApiModelProperty(value = "地区")
    private String areaCode;

    @ApiModelProperty(value = "地区")
    private String area;

    @ApiModelProperty(value = "逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "案件类型")
    private DepartmentType departmentType;

    @ApiModelProperty(value = "案件状态")
    private CollectionStatus collectionStatus;

    @ApiModelProperty(value = "行动代码")
    @Enumerated(EnumType.STRING)
    private FollowupBack followupBack;

    @ApiModelProperty(notes = "跟进时间")
    private Date followUpTime;

    @ApiModelProperty(value = "分案时间")
    private Date distributeDate;

    @ApiModelProperty(value = "出催时间")
    private Date endDate;

    @ApiModelProperty(value = "出催金额")
    private BigDecimal endAmount;

    @ApiModelProperty("案件标签")
    private String labelName;

    @ApiModelProperty(value = "案件金额")
    private BigDecimal caseMoney;

    @ApiModelProperty("永久催收员")
    private String currentCollectorRealName;

    @ApiModelProperty("临时催收员真实姓名")
    private String tempCollectorRealName;

    @ApiModelProperty("锁定催收员真实姓名")
    private String lockCollectorRealName;

    @ApiModelProperty("催收类型")
    private DepartmentType collectionType;

}
