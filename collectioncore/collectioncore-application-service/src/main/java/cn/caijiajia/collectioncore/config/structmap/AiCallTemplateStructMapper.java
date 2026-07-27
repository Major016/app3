package cn.caijiajia.collectioncore.config.structmap;


import cn.caijiajia.collectioncore.common.req.AiCallTemplateAddRequest;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateQueryRequest;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateUpdateRequest;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiCallTemplateStructMapper {

    public abstract AiCallTemplateResp mapTemplate(AiCallTemplate aiCallTemplate);

    @Mapping(target = "id", ignore = true)
    public abstract AiCallTemplate mapTemplateBO(AiCallTemplateAddRequest aiCallTemplateAddRequest);

    public abstract AiCallTemplate mapTemplateBOWithTemplateUpdateRequest(AiCallTemplateUpdateRequest aiCallTemplateUpdateRequest);


    public abstract AiCallTemplate mapTemplateBOWithTemplateQueryRequest(AiCallTemplateQueryRequest aiCallTemplateQueryRequest);
}
