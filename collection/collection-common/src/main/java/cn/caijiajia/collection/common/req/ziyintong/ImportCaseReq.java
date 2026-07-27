package cn.caijiajia.collection.common.req.ziyintong;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class ImportCaseReq {

    /**
     * batchVo : {"isHighFrequencyTel":1,"isAffiliatedPersonMsg":1,"isNormalMsg":1,"isHighFrequencyMsg":1,"isUrTel":1,"isAffiliatedPersonTel":1,"isNormalTel":1}
     * newBatch : true
     * caseBaseInfoList : [{"aCaseId":1046465,"contactVoList":[{"remark":"联系频繁","detail":"955391","type":"直系电话"}],"caseVo":{"totalPenalty":1697.4,"amount":21200,"overdueAmount":4459.05,"personCompany":"","gender":"男","loanType":"信贷","residualPrincipal":14917.41,"delegateAmount":0,"lastRepayDate":1493600407000,"mobile":"17632543245","statementDate":1,"idNo":"234333228877717823","loanAmount":20000,"monthlyRepay":920.55,"collectMethod":"回收","loanInstitutions":"公司名称","lastRepayAmount":920.55,"name":"杨小红","dateOfLoan":1467129600000,"repayedPeriods":10,"overdueDates":70,"loanPeriod":36,"loanProductName":"望牛","overdueStatus":1},"rateVo":{"commissionRateA":0.25,"platformRate":0.1,"startTime":1502331542858,"endTime":1507601942858}}]
     * token : aaaaa
     */

    /**
     * 身份信息 (用户账号密码校验通过后接口返回的token)
     */
    private String token;

    /**
     * 是否生产新的批次号 (注意每天最多只能生成4个批次)
     */
    private Boolean newBatch;

    /**
     * 授权信息
     */
    private BatchVoEntity batchVo;

    /**
     * 案件详细信息
     */
    private List<CaseBaseInfoListEntity> caseBaseInfoList;

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class BatchVoEntity {

        /**
         * isHighFrequencyTel : 1
         * isAffiliatedPersonMsg : 1
         * isNormalMsg : 1
         * isHighFrequencyMsg : 1
         * isUrTel : 1
         * isAffiliatedPersonTel : 1
         * isNormalTel : 1
         */

        //是否为高频次集中拨打(1是,0否)
        private String isHighFrequencyTel = "1";

        //是否向关联人发送短信
        private String isAffiliatedPersonMsg = "1";

        //是否为正常发送短信
        private String isNormalMsg = "1";

        //是否为高频次集中发送短信
        private String isHighFrequencyMsg = "1";

        //是否为透传拨打
        private String isUrTel = "1";

        //是否拨打关联人
        private String isAffiliatedPersonTel = "1";

        //是否为正常拨打
        private String isNormalTel = "1";

    }

    @AllArgsConstructor
    @NoArgsConstructor
    @Data
    @Builder
    public static class CaseBaseInfoListEntity {
        /**
         * aCaseId : 1046465
         * contactVoList : [{"remark":"联系频繁","detail":"955391","type":"直系电话"}]
         * caseVo : {"totalPenalty":1697.4,"amount":21200,"overdueAmount":4459.05,"personCompany":"","gender":"男","loanType":"信贷","residualPrincipal":14917.41,"delegateAmount":0,"lastRepayDate":1493600407000,"mobile":"17632543245","statementDate":1,"idNo":"234333228877717823","loanAmount":20000,"monthlyRepay":920.55,"collectMethod":"回收","loanInstitutions":"公司名称","lastRepayAmount":920.55,"name":"杨小红","dateOfLoan":1467129600000,"repayedPeriods":10,"overdueDates":70,"loanPeriod":36,"loanProductName":"望牛","overdueStatus":1}
         * rateVo : {"commissionRateA":0.25,"platformRate":0.1,"startTime":1502331542858,"endTime":1507601942858}
         */

        //甲方的进件号(要保证当天同一批次唯一性)
        private String aCaseId;

        //案件备注信息
        private String remark;

        //案件基础信息
        private CaseVoEntity caseVo;

        //联系人信息
        private List<ContactVoListEntity> contactVoList;

        //费率基本信息
        private RateVoEntity rateVo;


        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class ContactVoListEntity {
            /**
             * remark : 联系频繁
             * detail : 955391
             * type : 直系电话
             */

            private String name;

            //备注（关系）
            private String remark;

            //详细
            private String detail;

            //类别 直系电话，非直系电话，公司电话，家庭电话，QQ，微信，微博，邮箱，单位地址，家庭地址，户籍地址
            private String type;

            //电话来源
            private String detailSrc;

        }

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class CaseVoEntity {
            /**
             * totalPenalty : 1697.4
             * amount : 21200
             * overdueAmount : 4459.05
             * personCompany :
             * gender : 男
             * loanType : 信贷
             * residualPrincipal : 14917.41
             * delegateAmount : 0
             * lastRepayDate : 1493600407000
             * mobile : 17632543245
             * statementDate : 1
             * idNo : 234333228877717823
             * loanAmount : 20000
             * monthlyRepay : 920.55
             * collectMethod : 回收
             * loanInstitutions : 公司名称
             * lastRepayAmount : 920.55
             * name : 杨小红
             * dateOfLoan : 1467129600000
             * repayedPeriods : 10
             * overdueDates : 70
             * loanPeriod : 36
             * loanProductName : 望牛
             * overdueStatus : 1
             */

            //罚滞总额
            private Double totalPenalty;

            //签约金额
            private Double amount;

            //逾期总额
            private Double overdueAmount;

            //贷款客户所属公司
            private String personCompany;

            //性别
            private String gender;

            //贷款类型(信贷；抵押贷款；信用卡；消费金融)
            private String loanType;

            //剩余本金
            private Double residualPrincipal;

            //委托金额
            private Double delegateAmount;

            //最近一次还款时间
            private Date lastRepayDate;

            //账单日
            private Long statementDate;

            //放款金额
            private Double loanAmount;

            //月还款额
            private Double monthlyRepay;

            //催收方式：(回收；回退)
            private String collectMethod;

            //最近一次还款金额
            private Double lastRepayAmount;

            //姓名
            private String name;

            //年龄
            private Integer age;

            //已还期数
            private Long repayedPeriods;

            //逾期天数
            private Long overdueDates;

            //借款期数
            private Integer loanPeriod;

            //借款产品名称
            private String loanProductName;

            //案件逾期状态（传数字，1代表一个月，2代表2个月）
            private Integer overdueStatus;

            //身份证号
            private String idNo;

            //案件所在地
            private String address;

            //户籍
            private String householdRegister;

            //公司地址
            private String companyAddress;

            //常住地址
            private String permanentAddress;

            //客户手机号
            private String mobile;

            //贷款机构
            private String loanInstitutions;

            //放款日期
            private Date dateOfLoan;

            //借款日期
            private Date dateOfBorrow;

            //客户绑定划扣银行卡号
            private String boundBankCard;

        }

        @AllArgsConstructor
        @NoArgsConstructor
        @Data
        @Builder
        public static class RateVoEntity {
            /**
             * commissionRateA : 0.25
             * platformRate : 0.1
             * startTime : 1502331542858
             * endTime : 1507601942858
             */
            //佣金费率
            private Double commissionRateA;

            //平台服务费率
            private Double platformRate;

            //起委时间
            private Date startTime;

            //结委时间
            private Date endTime;

        }
    }
}
