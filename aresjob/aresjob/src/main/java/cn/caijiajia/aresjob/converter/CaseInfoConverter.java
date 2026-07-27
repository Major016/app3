package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcCaseInfo;
import cn.caijiajia.aresjob.datahub.domain.AdsAppCollectPushCustomerInfoDf;
import cn.caijiajia.aresjob.enums.AllocatedStatus;
import cn.caijiajia.collectionbase.algorithm.model.CaseInfoModel;
import cn.caijiajia.collectionbase.enums.Tenant;
import org.mapstruct.*;

import java.util.List;

/**
 * CaseInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CaseInfoConverter {

    /**
     * toPlcCaseInfo
     *
     * @param source AdsAppCollectPushCustomerInfoDf
     * @return PlcCaseInfo
     */
    @Mapping(target = "caseNumber", source = "customerNo")
    @Mapping(target = "historyMaxOverduePeriodDays", source = "historyMaxOverdueDays")
    @Mapping(target = "batchNumber", source = "batchNo")
    PlcCaseInfo toPlcCaseInfo(AdsAppCollectPushCustomerInfoDf source);

    /**
     * toPlcCaseInfoAfter
     * @param source AdsAppCollectPushCustomerInfoDf
     * @param target PlcCaseInfo
     */
    @AfterMapping
    default void toPlcCaseInfoAfter(AdsAppCollectPushCustomerInfoDf source, @MappingTarget PlcCaseInfo target) {
        target.setTotalLimit(source.getTotalLimit()==null?source.getTotalLimit():source.getTotalLimit().movePointLeft(2));
        target.setTotalUnpaidAmount(source.getTotalUnpaidAmount()==null?source.getTotalUnpaidAmount():source.getTotalUnpaidAmount().movePointLeft(2));
        target.setTotalOverdueAmount(source.getTotalOverdueAmount()==null?source.getTotalOverdueAmount():source.getTotalOverdueAmount().movePointLeft(2));
        target.setHistoryMaxOverdueAmount(source.getHistoryMaxOverdueAmount()==null?source.getHistoryMaxOverdueAmount():source.getHistoryMaxOverdueAmount().movePointLeft(2));
        target.setTotalOverduePrincipal(source.getTotalOverduePrincipal()==null?source.getTotalOverduePrincipal():source.getTotalOverduePrincipal().movePointLeft(2));
        target.setTotalUnpaidPrincipal(source.getTotalUnpaidPrincipal()==null?source.getTotalUnpaidPrincipal():source.getTotalUnpaidPrincipal().movePointLeft(2));
        target.setCurrentScheduleTotalAmount(source.getCurrentScheduleTotalAmount()==null?source.getCurrentScheduleTotalAmount():source.getCurrentScheduleTotalAmount().movePointLeft(2));
        target.setCollectionStatus("入催");
        target.setAllocatedStatus(AllocatedStatus.TO_BE_DISTRIBUTED.name());
        target.setTenantCode(Tenant.SHUHE.getCode());
    }

    /**
     * toCaseInfoModelList
     *
     * @param caseInfoList caseInfoList
     * @return List<CaseInfoModel>
     */
    List<CaseInfoModel> toCaseInfoModelList(List<PlcCaseInfo> caseInfoList);

    /**
     * toCaseInfoList
     *
     * @param caseInfoModelList caseInfoModelList
     * @return List<PlcCaseInfo>
     */
    List<PlcCaseInfo> toCaseInfoList(List<CaseInfoModel> caseInfoModelList);

}
