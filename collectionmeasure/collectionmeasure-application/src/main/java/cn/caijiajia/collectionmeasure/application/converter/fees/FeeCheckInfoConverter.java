package cn.caijiajia.collectionmeasure.application.converter.fees;

import cn.caijiajia.collectionmeasure.dto.req.CheckInfoPageReq;
import cn.caijiajia.collectionmeasure.dto.req.CheckInfoSumReq;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * FeeCheckInfoConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeeCheckInfoConverter {

    /**
     * 构建汇总查询条件
     * @param checkInfoPageReq checkInfoPageReq
     * @return CheckInfoSumReq
     */
    CheckInfoSumReq toSumReq(CheckInfoPageReq checkInfoPageReq);
}
