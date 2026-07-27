package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.SupplierBasicInfoReq;
import cn.caijiajia.collectionmeasure.dto.resp.SupplierInfoResp;
import cn.caijiajia.collectionmeasure.dto.resp.SupplierListResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeSupplierBasicInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Fee supplier basic info converter.
 *
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeSupplierBasicInfoConverter {

    /**
     * To fee supplier basic info fee supplier basic info.
     *
     * @param supplierBasicInfo the supplier basic info
     * @return the fee supplier basic info
     */
    @Mapping(target = "supplierType", ignore = true)
    FeeSupplierBasicInfo toFeeSupplierBasicInfo(SupplierBasicInfoReq supplierBasicInfo);

    /**
     * To supplier list list.
     *
     * @param supplierBasicInfos the supplier basic infos
     * @return the list
     */
    List<SupplierListResp> toSupplierList(List<FeeSupplierBasicInfo> supplierBasicInfos);

    /**
     * To fee supplier basic info resp supplier info resp . basic info.
     *
     * @param feeSupplierBasicInfo the fee supplier basic info
     * @return the supplier info resp . basic info
     */
    SupplierInfoResp.BasicInfo toFeeSupplierBasicInfoResp(FeeSupplierBasicInfo feeSupplierBasicInfo);

}
