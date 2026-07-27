package cn.caijiajia.aresplus.dto.req.outsource;

import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

@Data
public class BaseOutSourceCasePoolRequest {

    // 分页参数
    @ApiModelProperty("目前在第几页")
    private int page;

    @ApiModelProperty("本页的第几个")
    private int index;

    @ApiModelProperty("一页显示几条")
    private int size;

    @ApiModelProperty("排序条件")
    private List<String> sorts;

    @ApiModelProperty("案件池：1个人 2团队")
    private int type;

    //_______基本查询条件________

    @ApiModelProperty("当前客户号")
    private String currentCaseNumber;

    @ApiModelProperty(value = "账户号")
    private String uid;

    @ApiModelProperty(value = "uid数组")
    private List<String> uidList;

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号数组")
    private List<String> caseNumberList;

    @ApiModelProperty(notes = "分配状态")
    private String allocatedStatus;

    @ApiModelProperty("委外批次号")
    private String batchNo;

    @ApiModelProperty("委外批次号列表")
    private String batchNoList;

    @ApiModelProperty("批次手别")
    private String handLevel;

    @ApiModelProperty("人工标识")
    private String manualFlag;

    @ApiModelProperty(value = "电话码")
    private String phoneCode;

    @ApiModelProperty(value = "经办")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "规则码")
    private String ruleName;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCus;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiCnlLst;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("客户标签 包含")
    private String custTagInduce;

    @ApiModelProperty("客户标签 不包含")
    private String custTagNotInduce;

    @ApiModelProperty("客户标签")
    private String custTag;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty("进线标志")
    private Byte inboundTag;

    @ApiModelProperty("查询方式：0当天 1非当天")
    private String searchType;

    @ApiModelProperty("ptp电话码")
    private String ptpCode;

    @ApiModelProperty("委外状态")
    private String customerStatus;

    @ApiModelProperty("案件状态")
    private String collectionStatus;

    @ApiModelProperty("停催状态")
    private String stopCollectionStatus;

    @ApiModelProperty("机构渠道")
    private String tenantCode;

    //--范围查询

    @ApiModelProperty("委外开始日期Min")
    private Date entrustStartDateMin;

    @ApiModelProperty("委外开始日期Max")
    private Date entrustStartDateMax;

    @ApiModelProperty("委外到期日期Min")
    private Date entrustEndDateMin;

    @ApiModelProperty("委外到期日期Max")
    private Date entrustEndDateMax;

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty(value = "欠款总本金Min")
    private BigDecimal casePrincipalMin;

    @ApiModelProperty(value = "欠款总本金Max")
    private BigDecimal casePrincipalMax;

    @ApiModelProperty(value = "客户逾期总金额Min")
    private BigDecimal totalOverdueAmountMin;

    @ApiModelProperty(value = "客户逾期总金额Max")
    private BigDecimal totalOverdueAmountMax;

    @ApiModelProperty(value = "当天还款金额Min")
    private BigDecimal todayMoneyMin;

    @ApiModelProperty(value = "当天还款金额Max")
    private BigDecimal todayMoneyMax;

    @ApiModelProperty(value = "电话码时间Max")
    private Date latelyFollowupTimeMax;

    @ApiModelProperty(value = "电话码时间Min")
    private Date latelyFollowupTimeMin;

    @ApiModelProperty(value = "分案时间Min")
    private Date distributeTimeStart;

    @ApiModelProperty(value = "分案时间Max")
    private Date distributeTimeEnd;

    @ApiModelProperty("属性：NORMAL-普通 HELP-协催")
    private String attribute;

    @ApiModelProperty("协催")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;

    @ApiModelProperty("代替userToken的用户类")
    private BaseUserModel userModel;

    @ApiModelProperty(value = "有无协催:YES-有,NO-无")
    private String assistCollectorFlag;
}
