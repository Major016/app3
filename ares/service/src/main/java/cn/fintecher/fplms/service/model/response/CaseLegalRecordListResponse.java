package cn.fintecher.fplms.service.model.response;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseEntity;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.Column;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description:
 * @Date: 18:29 2021/4/9
 */
@Data
public class CaseLegalRecordListResponse extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("案件记录id")
    private Long caseId;

    @Column(columnDefinition = "varchar(50) comment '诉讼阶段'")
    @ApiModelProperty("诉讼阶段")
    private LegalStage legalStage;

    @ApiModelProperty("处理方式")
    private TreatmentType treatmentType;

    @ApiModelProperty("原告信息")
    private String plaintiffInfo;

    @ApiModelProperty("被告人姓名")
    private String defendantName;

    @ApiModelProperty("证件号")
    private String defendantNameId;

    @ApiModelProperty("法院/仲裁委")
    private String court;

    @ApiModelProperty("案号")
    private String legalCaseNum;

    @ApiModelProperty("是否保全")
    private CommonFlag isPreserve;

    @ApiModelProperty("保全金额")
    private BigDecimal preserveMoney;

    @ApiModelProperty("诉讼/保全费")
    private BigDecimal legalMoney;

    @ApiModelProperty("公告费")
    private BigDecimal noticeMoney;

    @ApiModelProperty("案件归属人")
    private String caseBelonger;

    @ApiModelProperty("法务档案编号")
    private String legalArchiveNo;

    @ApiModelProperty("法务档案存放地")
    private String legalArchiveAddr;

    @ApiModelProperty("法务案卷编号")
    private String legalRecordNo;

    @ApiModelProperty("法务案卷存放地")
    private String legalRecordAddr;

    @ApiModelProperty("立案备注")
    private String registerRemark;

    @ApiModelProperty("开庭时间")
    private Date openTime;

    @ApiModelProperty("开庭地点")
    private String openAddr;

    @ApiModelProperty("开庭人")
    private String openPerson;

    @ApiModelProperty("审判法官/仲裁员")
    private String judgeName;

    @ApiModelProperty("法官/仲裁员电话")
    private String judgeTel;

    @ApiModelProperty("庭审结果")
    private TrialResult trialResult;

    @ApiModelProperty("法律文书收到日")
    private Date documentReceiveDay;

    @ApiModelProperty("执行时效日期")
    private Date prescriptionDate;

    @ApiModelProperty("开庭备注")
    private String openRemark;

    @ApiModelProperty("被执行人")
    private String executePerson;

    @ApiModelProperty("执行立案时间")
    private Date executeTime;

    @ApiModelProperty("执行立案法院")
    private String enforcementCourt;

    @ApiModelProperty("执行案号")
    private String executeCaseNo;

    @ApiModelProperty("执行标的")
    private String executeSubject;

    @ApiModelProperty("执行法官电话")
    private String executeJudgeTel;

    @ApiModelProperty("评估公司")
    private String assessCompany;

    @ApiModelProperty("评估公司电话")
    private String assessCompanyTel;

    @ApiModelProperty("执行费用")
    private BigDecimal executeMoney;

    @ApiModelProperty("评估费用")
    private BigDecimal assessMoney;

    @ApiModelProperty("拍卖费用")
    private BigDecimal auctionMoney;

    @ApiModelProperty("车辆成交价")
    private BigDecimal carPrice;

    @ApiModelProperty("执行备注")
    private String executeRemark;

    @ApiModelProperty("结案原因")
    private CloseReason closeReason;

    @ApiModelProperty("垫付资本")
    private String advanceMoney;

    @ApiModelProperty("成本")
    private String cost;

    @ApiModelProperty("收回金额")
    private BigDecimal backMoney;

    @ApiModelProperty("差额")
    private BigDecimal difference;

    @ApiModelProperty("结案备注")
    private String closeRemark;

    @ApiModelProperty("是否立案")
    private CommonFlag isRegister;

    @ApiModelProperty("是否开庭")
    private CommonFlag isOpen;

    @ApiModelProperty("是否执行")
    private CommonFlag isExecute;

    @ApiModelProperty("是否结案")
    private CommonFlag isClose;

    @ApiModelProperty("诉讼案件id")
    private Long caseLegalRecordId;

    @ApiModelProperty("附件名称")
    private String fileName;

    @ApiModelProperty("附件备注")
    private String fileRemark;

    @ApiModelProperty("附件地址")
    private String fileUrl;
}
