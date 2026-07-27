package cn.caijiajia.aresplus.domain.vo.outsource;

import cn.caijiajia.aresplus.domain.vo.caseinfo.AbstractMutiCaseInfoQueryVo;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class OutsourceQueryVo extends AbstractMutiCaseInfoQueryVo {

    @ApiModelProperty("委外状态")
    private String customerStatus;

    @ApiModelProperty(notes = "分配状态")
    private String allocatedStatus;

    @ApiModelProperty("停催状态，YES-停催 NO-正常")
    private String stopCollectionStatus;

    @ApiModelProperty("委外批次号")
    private String batchNo;

    @ApiModelProperty("委外批次号列表")
    private List<String> batchNoList;

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("人工标识")
    private String manualFlag;

    @ApiModelProperty("委外开始日期Min")
    private Date entrustStartDateMin;

    @ApiModelProperty("委外开始日期Max")
    private Date entrustStartDateMax;

    @ApiModelProperty("委外到期日期Min")
    private Date entrustEndDateMin;

    @ApiModelProperty("委外到期日期Max")
    private Date entrustEndDateMax;

    @ApiModelProperty(value = "客户逾期总金额Min")
    private BigDecimal totalOverdueAmountMin;

    @ApiModelProperty(value = "客户逾期总金额Max")
    private BigDecimal totalOverdueAmountMax;

    @ApiModelProperty(value = "当天还款金额Min")
    private BigDecimal todayMoneyMin;

    @ApiModelProperty(value = "当天还款金额Max")
    private BigDecimal todayMoneyMax;

    @ApiModelProperty(value = "电话码")
    private String phoneCode;

    @ApiModelProperty(value = "电话码时间Max")
    private Date latelyFollowupTimeMax;

    @ApiModelProperty(value = "电话码时间Min")
    private Date latelyFollowupTimeMin;

    @ApiModelProperty(value = "规则码")
    private String ruleName;

    @ApiModelProperty("当前客户号")
    private String currentCaseNumber;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCus;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiCnlLst;

    @ApiModelProperty("客户标签 包含")
    private String custTagInduce;

    @ApiModelProperty("客户标签 不包含")
    private String custTagNotInduce;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty("进线标志")
    private Byte inboundTag;

    @ApiModelProperty("ptp电话码")
    private String ptpCode;

    @ApiModelProperty("是否默认查询")
    private Boolean isDefaultQuery;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;

    // 是否使用表Join
    /**
     * 是否使用案件信息扩展表
     */
    private Boolean useCaseInfoExt;

    @ApiModelProperty(value = "有无协催:YES-有,NO-无")
    private String assistCollectorFlag;

}
