package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.CheckInfoImportReq;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.FeeCheckInfoMiddle;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * The interface Fee check info middle converter.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeCheckInfoMiddleConverter {

    /**
     * To fee check info middle fee check info middle.
     *
     * @param checkInfoImportReq the check info import req
     * @return the fee check info middle
     */
    @Mapping(source = "staffName",target = "operator")
    FeeCheckInfoMiddle toFeeCheckInfoMiddle(CheckInfoImportReq checkInfoImportReq);
}
