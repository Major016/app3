package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.PerformBaseInfoListResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.PerformBaseInfo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * PerformBaseInfoConverter
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface PerformBaseInfoConverter {

    /**
     * 列表转换
     * @param performBaseInfos List<PerformBaseInfo>
     * @return List<PerformBaseInfoListResp>
     */
    List<PerformBaseInfoListResp> toListResp(List<PerformBaseInfo> performBaseInfos);

}