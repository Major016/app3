package cn.caijiajia.collectioncore.dataintegration.structmap;

import cn.caijiajia.collectioncore.common.resp.dataintegration.DataIntegrationTemplateResp;
import cn.caijiajia.collectioncore.dataintegration.pojo.bo.DataIntegrationTemplate;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface DataIntegrationStructMapper {

    /**
     * 数据集成模板数据转换
     *
     * @param dataIntegrationTemplate 数据集成模板
     * @return {@link DataIntegrationTemplateResp }
     */
    DataIntegrationTemplateResp toDataIntegrationTemplateResp(DataIntegrationTemplate dataIntegrationTemplate);
}
