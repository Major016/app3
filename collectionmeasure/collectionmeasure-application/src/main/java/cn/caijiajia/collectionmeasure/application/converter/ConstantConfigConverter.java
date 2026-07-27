package cn.caijiajia.collectionmeasure.application.converter;

import cn.caijiajia.collectionmeasure.dto.resp.QueryConstantConfigResp;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.ConstantConfig;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 常量配置转换器
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ConstantConfigConverter {

    /**
     * 查询常量配置
     * @param constantConfigs List<ConstantConfig>
     * @return List<QueryConstantConfigResp>
     */
    List<QueryConstantConfigResp> toQueryConstantConfigResp(List<ConstantConfig> constantConfigs);



}