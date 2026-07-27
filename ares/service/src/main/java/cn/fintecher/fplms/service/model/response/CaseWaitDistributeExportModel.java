package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.DataFromSource;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: chengyuanbo
 * @Date: 2020-04-30
 * @Description: 案件管理 待分配列表导出返回类
 */
@Data
public class CaseWaitDistributeExportModel{

    @ApiModelProperty(value = "申请号")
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

    @ApiModelProperty(value = "证件号")
    @ExcelAnno(cellName = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    @ExcelAnno(cellName = "手机号")
    private String mobileNo;

    @ApiModelProperty("放款日期")
    @ExcelAnno(cellName = "放款日期")
    private Date loanDate;

    @ApiModelProperty(notes = "业务团队名称")
    @ExcelAnno(cellName = "业务团队")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    @ExcelAnno(cellName = "贷款银行")
    private String bankName;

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

    @ApiModelProperty(notes = "数据来源")
    @ExcelAnno(cellName = "案件来源")
    private DataFromSource dataFromSource;

}
