package cn.caijiajia.collection.common.req.yundianmao;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @Auther: changyong
 * @Date: 2018/5/7 下午4:26
 * @Description: 云电猫案件上传封装实体类
 */
@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ImportCaseBaseInfoReq {

    /**
     * 身份信息 (用户账号密码校验通过后接口返回的token)
     */
    private String token;

    /**
     * batchNo 批次号
     */
    private String batchToken;

    //记录案件详细的信息
    private List<CaseBaseInfoVo> caseBaseInfoList;

    //案件设置信息
    private RobotCaseSettingVo caseSettingVo;

    /**
     * @Auther: changyong
     * @Date: 2018/5/7 下午4:26
     * @Description: 记录案件详细的信息
     */
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class CaseBaseInfoVo {
        //甲方的进件号(进件号要保证当天同一批次唯一性)
        private String aCaseId;
        //案件和本人基础信息
        private RobotCaseVo caseVo;
        //案件本人的通讯录等联系人信息
        private List<PropertyContactVo> contactVoList;

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class RobotCaseVo {//案件和本人基础信息
            private String name; //姓名
            private Long age;//年龄
            private String gender;//性别
            private String idNo; //身份证号
            private String address;
            private String householdRegister;
            private String companyAddress;
            private String permanentAddress;
            private String mobile; //客户手机号
            private String loanInstitutions; //贷款机构
            private Date dateOfLoan;
            private Integer loanPeriod;
            private Double amount;
            private Double loanAmount;
            private Double monthlyRepay;
            private Double residualPrincipal;
            private Double totalPenalty; //罚滞总额
            private Double overdueAmount; //逾期总额
            private Integer overdueStatus;
            private Date lastRepayDate;
            private Double lastRepayAmount;
            private String personCompany;
            private Integer overdueDates; //逾期天数（1 代表1天）
            private String loanType;
            private Double delegateAmount; //委托金额
            private String collectMethod;
            private Long repayedPeriods;
            private Long statementDate;
            private String loanProductName; //借款产品名称
            private String boundBankCard;
            private Double commissionRateA;
            private Date startTime;
            private Date endTime;
        }

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class PropertyContactVo {//案件本人的通讯录等联系人信息
            private String name;
            private String type;
            private String detail;
            private String remark;
            private String detailSrc;

        }

    }

    /**
     * @Auther: changyong
     * @Date: 2018/5/7 下午4:26
     * @Description: 案件设置信息
     */
    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class RobotCaseSettingVo {
        //可发送模板的类型：‘0’，短信；‘1’语音和短信
        private Integer sendType;
        //计划催收天数 参数配置
        private Integer planDays;
        //最高减免 传1，为1%
        private Integer planDiscount;
        //可催收对象-对本人催收：0，否；1是
        private Integer isSendObjectSelf;
        //可催收对象-对直系催收：0，否；1是
        private Integer isSendObjectDirect;
        //可催收对象-对非直系催收：0，否；1是
        private Integer isSendObjectNoDirect;
        //可催收对象-对直系催收：0，否；1是
        private Integer isSendObjectLoseRepair;
        //是否立即发送：0，否;1,是
        private Integer isSendNow;
        // 策略组id
        private Long groupId;
        //发送的模板id
        private Long templateId;
        //是否将【templateId】对应的模板立即发送给所有本人：0，否，1是
        private Integer isSendAllSelf;
    }

}
