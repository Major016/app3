package cn.fintecher.fplms.common.model.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CaseAndContactInfoResp {

    /**
     * 总逾期金额
     */
    private BigDecimal totalOverdueAmount;

    /**
     * 总欠款金额
     */
    private BigDecimal totalUnpaidAmount;

    /**
     * 总欠款本金
     */
    private BigDecimal totalUnpaidPrincipal;

    /**
     * 逾期天数
     */
    private Integer overdueDays;

    /**
     * 案件决策码
     */
    private String caseStrategyCode;

    /**
     * 联系人信息
     */
    private List<ContactInfoVo> contactInfoVos;


    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    public static class ContactInfoVo{
        /**
         * 联系人id
         */
        private Long contId;

        /**
         * 电话号码
         */
        private String phone;

        /**
         * 联系人类型
         */
        private String contactType;
    }





}