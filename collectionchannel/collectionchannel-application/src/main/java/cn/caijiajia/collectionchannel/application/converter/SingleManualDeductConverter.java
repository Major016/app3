package cn.caijiajia.collectionchannel.application.converter;

import cn.caijiajia.collectionchannel.domain.deduct.SingleManualDeduct;
import cn.caijiajia.collectionchannel.dto.req.deduct.DeductSingleManualReq;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * SingleManualDeductConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SingleManualDeductConverter {

    /**
     * 转化
     *
     * @param req req
     * @return SingleManualDeduct
     */
    SingleManualDeduct of(DeductSingleManualReq req);
}
