package cn.caijiajia.aresplus.dto.req.caseinfo;

import cn.caijiajia.aresplus.dto.common.BaseCommonSearchRequest;
import cn.caijiajia.aresplus.dto.enums.CaseMark;
import cn.caijiajia.aresplus.dto.enums.ReasonCode;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

@Data
public abstract class BaseCommonCaseBaseSearchRequest extends BaseCommonSearchRequest {

    @ApiModelProperty("代替userToken的用户类")
    private BaseUserModel userModel;

    // 分页参数
    @ApiModelProperty("目前在第几页")
    private int page;

    @ApiModelProperty("本页的第几个")
    private int index;

    @ApiModelProperty("一页显示几条")
    private int size;

    @ApiModelProperty("排序条件")
    private List<String> sorts;

    // -------------

    public static final int INT = 37;
    @ApiModelProperty(value = "账户号")
    private String caseNumber;

    @ApiModelProperty(value = "客户号列表")
    private List<String> caseNumberList;

    @ApiModelProperty(value = "客户号列表")
    private List<String> caseNumbers;

    @ApiModelProperty("uid")
    private String uid;

    @ApiModelProperty("uidList")
    private List<String> uidList;

    @ApiModelProperty("客户姓名")
    private String customerName;

    @ApiModelProperty("委托方id")
    private Long principalId;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "客户号")
    private String personalNo;

    @ApiModelProperty(value = "身份证号")
    private String idCard;

    @ApiModelProperty(value = "手机号")
    private String mobileNo;

    @ApiModelProperty(value = "账户总金额Min")
    private BigDecimal caseMoneyMin;

    @ApiModelProperty(value = "账户总金额Max")
    private BigDecimal caseMoneyMax;

    @ApiModelProperty(value = "欠款总本金Min")
    private BigDecimal casePrincipalMin;

    @ApiModelProperty(value = "欠款总本金Max")
    private BigDecimal casePrincipalMax;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal overdueAmountMin;

    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overdueAmountMax;

    @ApiModelProperty(value = "逾期阶段Max")
    private Integer overduePeriodMax;

    @ApiModelProperty(value = "逾期阶段Min")
    private Integer overduePeriodMin;

    @ApiModelProperty(value = "逾期天数Max")
    private Integer overdueDaysMax;

    @ApiModelProperty(value = "逾期天数Min")
    private Integer overdueDaysMin;

    @ApiModelProperty("还款日Max")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date payDateMax;

    @ApiModelProperty("还款日Min")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date payDateMin;

    @ApiModelProperty("账单日Max")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date billDateMax;

    @ApiModelProperty("账单日Min")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date billDateMin;

    @ApiModelProperty(value = "产品编号")
    private String productNo;

    @ApiModelProperty("队列代码")
    private String queueCode;

    @ApiModelProperty("队列名称")
    private String queueName;


    @ApiModelProperty("入催原因码")
    private ReasonCode reasonCode;

    @ApiModelProperty(value = "锁定时间Max")
    private Date lockTimeMax;

    @ApiModelProperty(value = "锁定时间Min")
    private Date lockTimeMin;

    @ApiModelProperty(value = "留案到期日期Max")
    private Date leaveDueDateMax;

    @ApiModelProperty(value = "留案到期日期Min")
    private Date leaveDueDateMin;

    @ApiModelProperty(value = "AT")
    private String custTag;

    @ApiModelProperty(value = "AT")
    private List<String> custTags;

    @ApiModelProperty(value = "CT")
    private String ct;

    @ApiModelProperty(value = "规则名称")
    private String ruleName;
    @ApiModelProperty(value = "规则码")
    private List<String> ruleCodes;

    @ApiModelProperty(value = "最新跟进时间Max")
    private Date followupTimeMax;

    @ApiModelProperty(value = "最新跟进时间Min")
    private Date followupTimeMin;

    @ApiModelProperty(value = "所属机构")
    private Long deptId;

    @ApiModelProperty(value = "机构号")
    private String companyCode;

    @ApiModelProperty(value = "组别号")
    private String deptNo;

    @ApiModelProperty(value = "经办代号")
    private String currentCollectorCode;

    @ApiModelProperty(value = "案件标色")
    private CaseMark caseMark;

    @ApiModelProperty(value = "出催时间Max")
    private Date bankcDateMax;

    @ApiModelProperty(value = "出催时间Min")
    private Date bankcDateMin;

    @ApiModelProperty(value = "手工标识")
    private String handworkCode;

    @ApiModelProperty(value = "手工标识")
    private List<String> handworkCodes;

    @ApiModelProperty(value = "留存到期日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date caseExpireDateStart;

    @ApiModelProperty(value = "留存到期日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private Date caseExpireDateEnd;

    @ApiModelProperty(notes = "案件总欠款金额max")
    private BigDecimal totalUnpaidAmountMax;
    @ApiModelProperty(notes = "案件总欠款金额max")
    private BigDecimal totalUnpaidAmountMin;

    @ApiModelProperty(value = "逾期阶段")
    private String overdueStatus;

    @ApiModelProperty(value = "账户逾期总金额Min")
    private BigDecimal overMoneyMin;
    @ApiModelProperty(value = "账户逾期总金额Max")
    private BigDecimal overMoneyMax;

    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;
    @ApiModelProperty(value = "协催催收员")
    private String assistCollectorRealName;

    @ApiModelProperty(value = "分案时间开始")
    private Date distributeTimeStart;
    @ApiModelProperty(value = "分案时间结束")
    private Date distributeTimeEnd;

    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTimeStart;
    @ApiModelProperty("最近电话码时间")
    private Date latelyFollowupTimeEnd;

    @ApiModelProperty("最近电话码")
    private String phoneCode;

    @ApiModelProperty("查询方式：0当天 1非当天")
    private Integer searchType;

    @ApiModelProperty("当日跟进状态 YES是 NO否")
    private String followupStatus;

    @ApiModelProperty(value = "协催到期日期开始")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDateStart;
    @ApiModelProperty(value = "协催到期日期结束")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date assistCaseExpireDateEnd;
    @ApiModelProperty("ptp电话码")
    private String ptpCode;

    @ApiModelProperty("API标识，例API/HB/MIX")
    private String apiCustomer;

    @ApiModelProperty("API渠道集，例PPD,TCJR,MEITUAN")
    private String apiChannelList;

    @ApiModelProperty("是否承诺还款留案案件")
    private Boolean isRetainedCase;

    @ApiModelProperty("进线标志")
    private Byte inboundTag;

    @ApiModelProperty("个人备注")
    private String caseRemark;

    @ApiModelProperty(value = "催员")
    private String collectorRealName;

    @ApiModelProperty(value = "主任")
    private String directorRealName;

    @ApiModelProperty(value = "主催MAJOR 协催-ASSIST")
    private String collectionType;

    @ApiModelProperty(value = "停催状态，YES-停催 NO-正常")
    private String stopCollectionStatus;

    public static Date endOfDay() {
        Calendar todayEnd = Calendar.getInstance();
        todayEnd.set(Calendar.HOUR, 23);
        todayEnd.set(Calendar.MINUTE, 59);
        todayEnd.set(Calendar.SECOND, 59);
        todayEnd.set(Calendar.MILLISECOND, 999);
        return todayEnd.getTime();
    }

    private static LocalDateTime dateToLocalDateTime(Date date) {
        return LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());

    }

    private static Date localDateTimeToDate(LocalDateTime localDateTime) {
        return Date.from(localDateTime.atZone(ZoneId.systemDefault()).toInstant());

    }
    public static Date atStartOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);

        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);

        return localDateTimeToDate(startOfDay);

    }

    public static Date atEndOfDay(Date date) {
        LocalDateTime localDateTime = dateToLocalDateTime(date);

        LocalDateTime endOfDay = localDateTime.with(LocalTime.MAX);

        return localDateTimeToDate(endOfDay);

    }

}