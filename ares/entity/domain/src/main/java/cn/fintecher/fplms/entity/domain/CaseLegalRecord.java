package cn.fintecher.fplms.entity.domain;

import cn.fintecher.fplms.common.enums.*;
import cn.fintecher.fplms.common.model.BaseEntity;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.Date;

/**
 * @Auther: xiaqun
 * @Description: 诉讼案件行动记录实体
 * @Date: 14:49 2021/2/27
 */
@Data
@Entity
@Table(name = "plc_case_legal_record")
@org.hibernate.annotations.Table(appliesTo = "plc_case_legal_record",comment = "诉讼案件记录表")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class CaseLegalRecord extends BaseEntity {
    private static final long serialVersionUID = -1L;
    @ApiModelProperty("案件id")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "case_id", columnDefinition = "bigint(20) comment '案件id'")
    private CaseInfo caseInfo;

    @Column(columnDefinition = "varchar(50) comment '诉讼阶段'")
    @ApiModelProperty("诉讼阶段")
    private LegalStage legalStage;

    @Column(columnDefinition = "varchar(50) comment '处理方式'")
    @ApiModelProperty("处理方式")
    private TreatmentType treatmentType;

    @Column(columnDefinition = "varchar(50) comment '原告信息'")
    @ApiModelProperty("原告信息")
    private String plaintiffInfo;

    @Column(columnDefinition = "varchar(50) comment '被告人姓名'")
    @ApiModelProperty("被告人姓名")
    private String defendantName;

    @Column(columnDefinition = "varchar(18) comment '证件号'")
    @ApiModelProperty("证件号")
    private String defendantNameId;

    @Column(columnDefinition = "varchar(50) comment '法院/仲裁委'")
    @ApiModelProperty("法院/仲裁委")
    private String court;

    @Column(columnDefinition = "varchar(50) comment '案号'")
    @ApiModelProperty("案号")
    private String legalCaseNum;

    @Column(columnDefinition = "varchar(50) comment '是否保全'")
    @ApiModelProperty("是否保全")
    private CommonFlag isPreserve;

    @Column(columnDefinition = "decimal(19,2) comment '保全金额'")
    @ApiModelProperty("保全金额")
    private BigDecimal preserveMoney;

    @Column(columnDefinition = "decimal(19,2) comment '诉讼/保全费'")
    @ApiModelProperty("诉讼/保全费")
    private BigDecimal legalMoney;

    @Column(columnDefinition = "decimal(19,2) comment '公告费'")
    @ApiModelProperty("公告费")
    private BigDecimal noticeMoney;

    @Column(columnDefinition = "varchar(50) comment '案件归属人'")
    @ApiModelProperty("案件归属人")
    private String caseBelonger;

    @Column(columnDefinition = "varchar(50) comment '法务档案编号'")
    @ApiModelProperty("法务档案编号")
    private String legalArchiveNo;

    @Column(columnDefinition = "varchar(50) comment '法务档案存放地'")
    @ApiModelProperty("法务档案存放地")
    private String legalArchiveAddr;

    @Column(columnDefinition = "varchar(50) comment '法务案卷编号'")
    @ApiModelProperty("法务案卷编号")
    private String legalRecordNo;

    @Column(columnDefinition = "varchar(50) comment '法务案卷存放地'")
    @ApiModelProperty("法务案卷存放地")
    private String legalRecordAddr;

    @Column(columnDefinition = "varchar(255) comment '立案备注'")
    @ApiModelProperty("立案备注")
    private String registerRemark;

    @Column(columnDefinition = "datetime comment '开庭时间'")
    @ApiModelProperty("开庭时间")
    private Date openTime;

    @Column(columnDefinition = "varchar(50) comment '开庭地点'")
    @ApiModelProperty("开庭地点")
    private String openAddr;

    @Column(columnDefinition = "varchar(50) comment '开庭人'")
    @ApiModelProperty("开庭人")
    private String openPerson;

    @Column(columnDefinition = "varchar(50) comment '审判法官/仲裁员'")
    @ApiModelProperty("审判法官/仲裁员")
    private String judgeName;

    @Column(columnDefinition = "varchar(50) comment '法官/仲裁员电话'")
    @ApiModelProperty("法官/仲裁员电话")
    private String judgeTel;

    @Column(columnDefinition = "varchar(50) comment '庭审结果'")
    @ApiModelProperty("庭审结果")
    private TrialResult trialResult;

    @Column(columnDefinition = "datetime comment '法律文书收到日'")
    @ApiModelProperty("法律文书收到日")
    private Date documentReceiveDay;

    @Column(columnDefinition = "datetime comment '执行时效日期'")
    @ApiModelProperty("执行时效日期")
    private Date prescriptionDate;

    @Column(columnDefinition = "varchar(255) comment '开庭备注'")
    @ApiModelProperty("开庭备注")
    private String openRemark;

    @Column(columnDefinition = "varchar(50) comment '被执行人'")
    @ApiModelProperty("被执行人")
    private String executePerson;

    @Column(columnDefinition = "datetime comment '执行立案时间'")
    @ApiModelProperty("执行立案时间")
    private Date executeTime;

    @Column(columnDefinition = "varchar(50) comment '执行立案法院'")
    @ApiModelProperty("执行立案法院")
    private String enforcementCourt;

    @Column(columnDefinition = "varchar(50) comment '执行案号'")
    @ApiModelProperty("执行案号")
    private String executeCaseNo;

    @Column(columnDefinition = "varchar(50) comment '执行标的'")
    @ApiModelProperty("执行标的")
    private String executeSubject;

    @Column(columnDefinition = "varchar(50) comment '执行法官电话'")
    @ApiModelProperty("执行法官电话")
    private String executeJudgeTel;

    @Column(columnDefinition = "varchar(50) comment '评估公司'")
    @ApiModelProperty("评估公司")
    private String assessCompany;

    @Column(columnDefinition = "varchar(50) comment '评估公司电话'")
    @ApiModelProperty("评估公司电话")
    private String assessCompanyTel;

    @Column(columnDefinition = "decimal(19,2) comment '执行费用'")
    @ApiModelProperty("执行费用")
    private BigDecimal executeMoney;

    @Column(columnDefinition = "decimal(19,2) comment '评估费用'")
    @ApiModelProperty("评估费用")
    private BigDecimal assessMoney;

    @Column(columnDefinition = "decimal(19,2) comment '拍卖费用'")
    @ApiModelProperty("拍卖费用")
    private BigDecimal auctionMoney;

    @Column(columnDefinition = "decimal(19,2) comment '车辆成交价'")
    @ApiModelProperty("车辆成交价")
    private BigDecimal carPrice;

    @Column(columnDefinition = "varchar(255) comment '执行备注'")
    @ApiModelProperty("执行备注")
    private String executeRemark;

    @Column(columnDefinition = "varchar(50) comment '结案原因'")
    @ApiModelProperty("结案原因")
    private CloseReason closeReason;

    @Column(columnDefinition = "varchar(50) comment '垫付资本'")
    @ApiModelProperty("垫付资本")
    private String advanceMoney;

    @Column(columnDefinition = "varchar(50) comment '成本'")
    @ApiModelProperty("成本")
    private String cost;

    @Column(columnDefinition = "decimal(19,2) comment '收回金额'")
    @ApiModelProperty("收回金额")
    private BigDecimal backMoney;

    @Column(columnDefinition = "decimal(19,2) comment '差额'")
    @ApiModelProperty("差额")
    private BigDecimal difference;

    @Column(columnDefinition = "varchar(255) comment '结案备注'")
    @ApiModelProperty("结案备注")
    private String closeRemark;

    @Column(columnDefinition = "varchar(10) comment '是否立案'")
    @ApiModelProperty("是否立案")
    private CommonFlag isRegister;

    @Column(columnDefinition = "varchar(10) comment '是否开庭'")
    @ApiModelProperty("是否开庭")
    private CommonFlag isOpen;

    @Column(columnDefinition = "varchar(10) comment '是否执行'")
    @ApiModelProperty("是否执行")
    private CommonFlag isExecute;

    @Column(columnDefinition = "varchar(10) comment '是否结案'")
    @ApiModelProperty("是否结案")
    private CommonFlag isClose;

}
