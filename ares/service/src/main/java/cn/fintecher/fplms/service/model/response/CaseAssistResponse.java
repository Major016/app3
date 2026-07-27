package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * @author
 */
@Data
public class CaseAssistResponse {

    @ApiModelProperty("案件ID")
    private Long caseId;

    @ApiModelProperty("ID")
    private Long id;

    @ApiModelProperty("申请号")
    private String caseNumber;

    @ApiModelProperty(value = "客户姓名")
    private String personalName;

    @ApiModelProperty(value = "证件号码")
    private String idCard;

    @ApiModelProperty(value = "联系电话")
    private String mobileNo;

    @ApiModelProperty(value = "现住址")
    private String localAddress;

    @ApiModelProperty("协催部门ID")
    private String departId;

    @ApiModelProperty(value = "产品名称")
    private String productName;

    @ApiModelProperty(value = "产品类型")
    private String productCategory;

    @ApiModelProperty(value = "顾客类型")
    private CustomerCategory customerCategory;

    @ApiModelProperty("协催持案天数")
    private Integer holdDays;

    @ApiModelProperty("留案标志")
    private CommonFlag leaveCaseFlag;

    @ApiModelProperty("打标标记（0-无，1-红色，2-蓝色，3-黄色）")
    private CaseMark caseMark;

    @ApiModelProperty("协催公司code码")
    private String companyCode;

    @ApiModelProperty("协催方式")
    private AssistType assistType;

    @ApiModelProperty("协催结束标识（0-手动结束，1-自动结束）")
    private Integer assistCloseFlag;

    @ApiModelProperty("留案操作日期")
    private Date leaveDate;

    @ApiModelProperty("当前催收员")
    private String currentCollectorName;

    @ApiModelProperty("协催员")
    private Long assistCollector;

    @ApiModelProperty("协催员")
    private String assistCollectorName;

    @ApiModelProperty("欠款金额")
    private BigDecimal overdueAmount;

    @ApiModelProperty("逾期期数")
    private Integer overduePeriod;

    @ApiModelProperty("逾期天数")
    private Integer overdueDays;

    @ApiModelProperty("诉讼编号")
    private String lawNumber;

    @ApiModelProperty("案件创建时间")
    private Date flowInTime;

    @ApiModelProperty("地址类型")
    private AddressType addressType;

    @ApiModelProperty("详细地址")
    private String addressDetail;

    @ApiModelProperty("区域")
    private String areaId;

    @ApiModelProperty("协催结束时间")
    private Date visitEndDate;

    @ApiModelProperty("协催状态")
    private AssistStatus assistStatus;

    @ApiModelProperty("跟进时间")
    private Date followTime;

    @ApiModelProperty("行动代码")
    private FollowupBack followupBack;

    @ApiModelProperty("留案到期日期")
    private Date leaveEndDate;

    @ApiModelProperty("案件分配时间")
    private Date caseDistributeTime;

    @ApiModelProperty("调查结果")
    private SurveyResults surveyResults;

    @ApiModelProperty("步骤")
    private LawerStatus lawerStatus;

    @ApiModelProperty("诉讼类型")
    private LawsuitFollowType lawsuitFollowType;

    @ApiModelProperty("操作时间")
    private Date createTime;

    @ApiModelProperty("案件标签")
    private String labelName;

    @ApiModelProperty(value = "案件金额")
    private BigDecimal caseMoney;

    @ApiModelProperty(value = "批次号")
    private String batchNumber;

    @ApiModelProperty("委托方")
    private String principalName;

    @ApiModelProperty(value = "放款日期")
    private Date loanDate;

    @ApiModelProperty(notes = "业务团队名称")
    private String partnerName;

    @ApiModelProperty(notes = "贷款银行名称")
    private String bankName;

    @ApiModelProperty("组织机构名称(主催)")
    private String mainDeptName;

    @ApiModelProperty("逾期阶段")
    private String overdueStage;

    @ApiModelProperty(value = "催收员")
    private String currentCollectorRealName;

    @ApiModelProperty(value = "贷款金额")
    private BigDecimal loanAmount;

    @ApiModelProperty("贷款期数")
    private Integer loanPeriod;

    @ApiModelProperty(value = "业务承接地")
    private String businessAddress;

    @ApiModelProperty(value = "上牌地")
    private String boardAddress;

    @ApiModelProperty(value = "车牌号")
    private String plateNum;

    @ApiModelProperty(notes = "协催来源")
    private DepartmentType collectionType;

    @ApiModelProperty(value = "个人催收剩余天数")
    private Integer personalCollectionRemainingDays;

    @ApiModelProperty("组织机构名称(协催)")
    private String deptName;

}
