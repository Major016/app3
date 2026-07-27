package cn.caijiajia.collection.bo;

import cn.caijiajia.collection.datahub.domain.*;
import cn.caijiajia.collection.datahub.mapper.*;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
public enum BatchNoTableEnum {

    ZHIMA_FEED_BACK_DATA_SOURCE(ZhimaFeedBackDataSourceMapper.class, ZhimaFeedBackDataSourceExample.class,
            ZhimaFeedBackDataSource.class),

    RISK_PRODUCT_ADJUST_INFO(RiskProductAdjustInfoMapper.class, RiskProductAdjustInfoExample.class,
            RiskProductAdjustInfo.class),
    RISK_SUPPLIER_RESEARCH(RiskSupplierResearchMapper.class, RiskSupplierResearchExample.class,
            RiskSupplierResearch.class),
    RISK_CUSTOMER_ADJUST_LIMIT(RiskCustomerAdjustLimitMapper.class, RiskCustomerAdjustLimitExample.class,
            RiskCustomerAdjustLimit.class),
    FOCUS_LOAN_REPAYMENT(FocusLoanRepaymentMapper.class, FocusLoanRepaymentExample.class,
            FocusLoanRepayment.class),
    USER_AUDIT_INFO(UserAuditInfoMapper.class, UserAuditInfoExample.class, UserAuditInfo.class),
    ADJUST_CREDIT_INFO(AdjustCreditInfoMapper.class, AdjustCreditInfoExample.class, AdjustCreditInfo.class),

    TND_GUARD_REPORT(TndGuardReportListMapper.class, TndGuardReportListExample.class, TndGuardReportList.class),

    LIGHT_AUDIT_UID(LightAuditUidMapper.class, LightAuditUidExample.class, LightAuditUid.class),

    RISK_CUSTOM_BEHAVIOR_SCORE_CARD(RiskCustomBehaviorScoreCardMapper.class,RiskCustomBehaviorScoreCardExample.class,RiskCustomBehaviorScoreCard.class);


    @Getter
    private Class<?> mapperClazz;

    @Getter
    private Class<?> exampleClazz;

    @Getter
    private Class<?> domainClazz;
}
