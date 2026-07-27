package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.AccountInfoReq;
import cn.caijiajia.collectionmeasure.dto.resp.SupplierInfoResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeSupplierAccountInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Fee supplier account info converter.
 *
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeSupplierAccountInfoConverter {

    /**
     * To fee supplier account info list.
     *
     * @param accountInfoReqs the account info reqs
     * @return the list
     */
    List<FeeSupplierAccountInfo> toFeeSupplierAccountInfo(List<AccountInfoReq> accountInfoReqs);

    /**
     * To account info resp list.
     *
     * @param feeSupplierAccountInfos the fee supplier account infos
     * @return the list
     */
    List<SupplierInfoResp.AccountInfoResp> toAccountInfoResp(List<FeeSupplierAccountInfo> feeSupplierAccountInfos);
}
