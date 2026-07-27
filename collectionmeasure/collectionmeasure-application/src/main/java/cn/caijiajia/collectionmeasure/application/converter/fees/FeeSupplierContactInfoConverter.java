package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.ContactInfoReq;
import cn.caijiajia.collectionmeasure.dto.resp.SupplierInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeSupplierContactInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Fee supplier contact info converter.
 *
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeSupplierContactInfoConverter {

    /**
     * To fee supplier contact info list.
     *
     * @param contactInfoReq the contact info req
     * @return the list
     */
    List<FeeSupplierContactInfo> toFeeSupplierContactInfo(List<ContactInfoReq> contactInfoReq);

    /**
     * Contact infos list.
     *
     * @param contactInfoList the contact info list
     * @return the list
     */
    List<SupplierInfoResp.ContactInfoResp> contactInfos(List<FeeSupplierContactInfo> contactInfoList);
}
