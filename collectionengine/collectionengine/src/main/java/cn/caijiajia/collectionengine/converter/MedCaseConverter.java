package cn.caijiajia.collectionengine.converter;

import cn.caijiajia.collectionengine.domain.collectionengine.MedCaseResult;
import cn.caijiajia.collectionengine.req.SaveMedCaseResultActionReq;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * MedCaseConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface MedCaseConverter {

    /**
     * toMedCaseResult
     *
     * @param req req
     * @return MedCaseResult
     */
    MedCaseResult toMedCaseResult(SaveMedCaseResultActionReq req);
}
