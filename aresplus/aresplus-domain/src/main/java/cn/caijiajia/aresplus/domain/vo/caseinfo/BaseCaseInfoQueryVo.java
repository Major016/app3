package cn.caijiajia.aresplus.domain.vo.caseinfo;

import cn.caijiajia.aresplus.domain.bo.caseinfo.SortBo;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

/**
 * 基本按键查询请求封装，用途:查询数据库
 * @author wudi
 */
@Data
@ApiModel(value = "BaseCaseInfoQueryVo", description = "基本案件查询请求")
public class BaseCaseInfoQueryVo {
    // 是否使用表Join
    /**
     * 是否使用案件信息扩展表
     */
    private Boolean useCaseInfoExt;
    /**
     * 是否使用案件分案信息扩展表
     */
    private Boolean useCaseInfoRecordExt;

    // UserModel 数据
    @ApiModelProperty("是否管理员")
    private boolean isAdmin;

    @ApiModelProperty("案件池：1个人 2团队")
    private int type;

    @ApiModelProperty("用户ID")
    private Long userId;

    @ApiModelProperty("所有下级部门id")
    private List<Long> deptIds;

    @ApiModelProperty(value = "机构ID")
    private Long deptId;

    @ApiModelProperty(value = "userId列表")
    private List<Long> userIds;

    @ApiModelProperty(value = "数据权限类型")
    private String dataAuth;

    //__________ 排序条件

    @ApiModelProperty("排序条件")
    private List<String> sorts;

    @ApiModelProperty("排序条件")
    private List<SortBo> sortsV2;

    @ApiModelProperty("个人案件池选择的第几条")
    private int page;

    @ApiModelProperty("一页显示几条")
    private int size;

    @ApiModelProperty("当前页")
    private int index;

    // ---------------- 全部，新案，存量案，PTP案，呼入案
    @ApiModelProperty("上次进线时间")
    private Date lastInboundTime;

    @ApiModelProperty("搜索类型，当天/非当天,2-实时逾期金额>0")
    private Integer searchType;

    @ApiModelProperty("ptpCode")
    private String ptpCode;

    @ApiModelProperty("来源")
    private String source;

    // ________________
    // 承诺还款留案案件
    private List<String> retainedCases;

    @ApiModelProperty(value = "具有指定用户标签的案件")
    private List<String> userTagCaseNumbers;

    private String tenantCode;

    @ApiModelProperty(value = "规则码")
    private List<String> ruleCodes;

    @ApiModelProperty(value = "停催可见规则码", hidden = true)
    private List<String> stopCollectionWhiteRuleCode;

    @ApiModelProperty("规则名称")
    private String ruleName;

    @ApiModelProperty("案件状态")
    private String collectionStatus;

    // 通用
    // ________________

    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty("客户号列表")
    private List<String> caseNumberList;

    @ApiModelProperty("客户号列表")
    private List<String> caseNumbers;

    @ApiModelProperty("客户姓名:模糊查询")
    private String customerName;

    @ApiModelProperty("客户姓名:精确查询")
    private String customerNameEq;

    @ApiModelProperty("用户uid")
    private String uid;

    @ApiModelProperty("用户uid列表")
    private List<String> uidList;

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty(value = "逾期阶段")
    private List<String> overdueStatus;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal overMoneyMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overMoneyMax;

    @ApiModelProperty(notes = "案件总欠款金额max")
    private BigDecimal totalUnpaidAmountMax;

    @ApiModelProperty(notes = "案件总欠款金额max")
    private BigDecimal totalUnpaidAmountMin;

    @ApiModelProperty(value = "欠款总本金Min")
    private BigDecimal casePrincipalMin;

    @ApiModelProperty(value = "欠款总本金Max")
    private BigDecimal casePrincipalMax;

    @ApiModelProperty(value = "AT 客户标签")
    private String custTag;

    @ApiModelProperty(value = "AT 客户标签")
    private List<String> custTags;

    @ApiModelProperty("属性：NORMAL-普通 HELP-协催")
    private String attribute;

    @ApiModelProperty(value = "任务标记")
    private String handworkCode;

    @ApiModelProperty(value = "任务标记")
    private List<String> handworkCodes;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty(value = "最新跟进时间Max")
    private Date followupTimeMax;

    @ApiModelProperty(value = "最新跟进时间Min")
    private Date followupTimeMin;

    @ApiModelProperty("当日跟进状态 YES是 NO否")
    private String followupStatus;

    @ApiModelProperty(value = "分案时间开始")
    private Date distributeTimeStart;

    @ApiModelProperty(value = "分案时间结束")
    private Date distributeTimeEnd;

    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTimeStart;

    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTimeEnd;

    @ApiModelProperty("承诺还款留案案件 YES是 NO否")
    private Boolean isRetainedCase;

    @ApiModelProperty("个人备注")
    private String caseRemark;

    @ApiModelProperty(value = "催员")
    private String collectorRealName;

    @ApiModelProperty(value = "主任")
    private String directorRealName;

    @ApiModelProperty(value = "主催MAJOR 协催-ASSIST")
    private String collectionType;

    @ApiModelProperty(value = "停催状态 YES是 NO否")
    private String stopCollectionStatus;

    @ApiModelProperty(value = "协催到期日期开始")
    private Date assistCaseExpireDateStart;

    @ApiModelProperty(value = "协催到期日期结束")
    private Date assistCaseExpireDateEnd;

    @ApiModelProperty(value = "催收达成 N-未完成 Y-已完成")
    private String collectionAchieve;
}
