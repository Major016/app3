package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsAddReq;
import cn.caijiajia.collectioncore.common.req.AiCallTemplateParamsUpdateReq;
import cn.caijiajia.collectioncore.common.resp.AiCallTemplateParamsDetailResp;
import cn.caijiajia.collectioncore.common.vo.AiCallTemplateParamsVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class AiCallTemplateParamsStructMapper {


    @Mapping(source = "apiField", target = "paramKey")
    @Mapping(source = "fieldName", target = "paramName")
    public abstract AiCallTemplateParams mapTemplateParams(AiCallTemplateParamsAddReq aiCallTemplateParamsAddReq);


    @Mapping(source = "fieldName", target = "paramName")
    public abstract AiCallTemplateParams mapTemplateParams(AiCallTemplateParamsUpdateReq aiCallTemplateParamsUpdateReq);


    @Mapping(target = "apiField", source = "paramKey")
    @Mapping(target = "fieldName", source = "paramName")
    public abstract AiCallTemplateParamsDetailResp mapTemplateParamsResp(AiCallTemplateParams aiCallTemplateParams);


    @Mapping(target = "apiField", source = "paramKey")
    @Mapping(target = "fieldName", source = "paramName")
    public abstract AiCallTemplateParamsVo mapTemplateParamsVo(AiCallTemplateParams aiCallTemplateParams);


}