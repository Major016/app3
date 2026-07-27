package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.FeeTypeAddReq;
import cn.caijiajia.collectionmeasure.dto.resp.FeeTypePageResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeTypeInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * The interface Fee type info converter.
 *
 * @author admin
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeTypeInfoConverter {

    /**
     * To fee type info fee type info.
     *
     * @param req the req
     * @return the fee type info
     */
    FeeTypeInfo toFeeTypeInfo(FeeTypeAddReq req);

    /**
     * To fee type page resp fee type page resp.
     *
     * @param feeTypeInfo the fee type info
     * @return the fee type page resp
     */
    FeeTypePageResp toFeeTypePageResp(FeeTypeInfo feeTypeInfo);
}
