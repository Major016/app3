package cn.caijiajia.collection.converter;

import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * FeatureStoreConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface FeatureStoreConverter {

    /**
     * featureStoreReq2FetchFeatureReq
     *
     * @param req req
     * @return FetchFeatureReq
     */
    FetchFeatureReq featureStoreReq2FetchFeatureReq(FeatureStoreReq req);

}
