package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.ares.domain.PlcLoanInfo;
import cn.caijiajia.aresjob.ares.domain.PlcPersonalContact;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerContactInfoDi;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushOrderInfoDf;
import cn.caijiajia.aresjob.enums.AllocatedStatus;
import cn.caijiajia.collectionbase.enums.Tenant;
import org.mapstruct.*;

/**
 * OrderInfoConverter
 *
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface OrderInfoConverter {

    /**
     * toPlcLoanInfo
     *
     * @param source AdsAppCollectPushOrderInfoDf
     * @return PlcLoanInfo
     */
    @Mapping(target = "caseNumber", source = "customerNo")
    @Mapping(target = "loanNo", source = "orderNo")
    @Mapping(target = "orderAmount", source = "orderPrinciple")
    PlcLoanInfo toPlcLoanInfo(AdsAppCollectPushOrderInfoDf source);

    /**
     * toPlcLoanInfoAfter
     * @param source AdsAppCollectPushOrderInfoDf
     * @param target  PlcLoanInfo
     */
    @AfterMapping
    default void toPlcLoanInfoAfter(AdsAppCollectPushOrderInfoDf source, @MappingTarget PlcLoanInfo target) {
        target.setOrderPrinciple(source.getOrderPrinciple()==null?source.getOrderPrinciple():source.getOrderPrinciple().movePointLeft(2));
        target.setAccountLimit(source.getAccountLimit()==null?source.getAccountLimit():source.getAccountLimit().movePointLeft(2));
        target.setCollectionStatus("入催");
        target.setTenantCode(Tenant.SHUHE.getCode());
    }
}
