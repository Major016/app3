package cn.caijiajia.collection.converter;

import cn.caijiajia.collection.ares.domain.PlcFetchCollectBpmInfo;
import cn.caijiajia.collection.bo.CollectionBpmMsgBo;
import cn.caijiajia.collection.bo.ExcelCollectPushAllBpmRgcjBo;
import cn.caijiajia.collection.bo.ExcelCollectPushAllBpmRgsmsBo;
import cn.caijiajia.collection.common.req.featurestore.FeatureStoreReq;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushAllBpmRgcjDi;
import cn.caijiajia.collection.datahub.domain.AdsAppCollectPushAllBpmRgsmsDi;
import cn.caijiajia.magicquery.pojo.FetchFeatureReq;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * CollectionBpmConverter
 *
 * @author qiumingli
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CollectionBpmConverter {

    /**
     * 转换为PlcFetchCollectBpmInfo
     * @param bo bo
     * @return PlcFetchCollectBpmInfo
     */
    @Mapping(target = "applyContext", ignore = true)
    PlcFetchCollectBpmInfo toPlcFetchCollectBpmInfo(CollectionBpmMsgBo bo);

    /**
     * 转换为ExcelCollectPushAllBpmRgcjBo
     * @param bos bos
     * @return ExcelCollectPushAllBpmRgcjBo
     */
    List<ExcelCollectPushAllBpmRgcjBo> toExcelCollectPushAllBpmRgcjBo(List<AdsAppCollectPushAllBpmRgcjDi> bos);

    List<ExcelCollectPushAllBpmRgsmsBo> toExcelCollectPushAllBpmRgsmsBo(List<AdsAppCollectPushAllBpmRgsmsDi> bos);

}
