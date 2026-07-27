package cn.fintecher.fplms.service.model;

import cn.fintecher.fplms.common.annotation.ExcelAnno;
import cn.fintecher.fplms.common.enums.CloseCaseCause;
import cn.fintecher.fplms.common.enums.LegalHandleType;
import cn.fintecher.fplms.common.enums.PlaintiffInformation;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @Author: jian.li
 * @Description: 案件查找的跟进记录导出
 * @Date 2019/3/19
 */
@Data
public class CaseSearchExportLegalFollowModel {

    @ApiModelProperty(value = "案件编号")
    @ExcelAnno(cellName = "案件编号")
    private String caseNumber;

    @ApiModelProperty(value = "逾期阶段")
    @ExcelAnno(cellName = "逾期阶段")
    private String overdueStage;

    @ApiModelProperty(value = "催记类型")
    @ExcelAnno(cellName = "催记类型")
    private String followupType;

    @ApiModelProperty(value = "立案处理方式")
    @ExcelAnno(cellName = "立案处理方式")
    private LegalHandleType legalHandleType;

    @ApiModelProperty(value = "原告信息")
    @ExcelAnno(cellName = "原告信息")
    private PlaintiffInformation plaintiffInformation;

    @ApiModelProperty(value = "被告人姓名")
    @ExcelAnno(cellName = "被告人姓名")
    private String personalName;

    @ApiModelProperty(value = "证件号码")
    @ExcelAnno(cellName = "证件号码")
    private String idCard;

    @ApiModelProperty(value = "法院/仲裁委名称")
    @ExcelAnno(cellName = "法院/仲裁委名称")
    private String courtName;

    @ApiModelProperty(value = "立案案号")
    @ExcelAnno(cellName = "立案案号")
    private String indexNumber;

    @ApiModelProperty(value = "案件归属人")
    @ExcelAnno(cellName = "案件归属人")
    private String belongName;

    @ApiModelProperty("开庭时间")
    @ExcelAnno(cellName = "开庭时间")
    private Date comeUpTime;

    @ApiModelProperty("开庭地点")
    @ExcelAnno(cellName = "开庭地点")
    private String comeUpPlace;

    @ApiModelProperty("开庭人")
    @ExcelAnno(cellName = "开庭人")
    private String comeUpName;

    @ApiModelProperty("法律文书收到日")
    @ExcelAnno(cellName = "法律文书收到日")
    private Date legalInstrumentDate;

    @ApiModelProperty(value = "被执行人")
    @ExcelAnno(cellName = "被执行人")
    private String beExecutor;

    @ApiModelProperty("执行立案时间")
    @ExcelAnno(cellName = "执行立案时间")
    private Date executeDate;

    @ApiModelProperty(value = "执行立案法院")
    @ExcelAnno(cellName = "执行立案法院")
    private String executeCourtName;

    @ApiModelProperty(value = "执行案号")
    @ExcelAnno(cellName = "执行案号")
    private String executeNumber;

    @ApiModelProperty("执行标的")
    @ExcelAnno(cellName = "执行标的")
    private BigDecimal executeObject;

    @ApiModelProperty(value = "结案原因")
    @ExcelAnno(cellName = "结案原因")
    private CloseCaseCause closeCaseCause;


}
