package cn.caijiajia.collectioncore.config.structmap;


import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualitySelfParamDefineSaveReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.common.resp.QualitySelfParamDefineResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualitySelfParamDefine;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class QualitySelfParamDefineStructMapper {

    /**
     * 查询请求转换
     * @param queryReq
     * @return
     */
    public abstract QualitySelfParamDefine mapSelfParamDefine(QualitySelfParamDefineQueryReq queryReq);

    /**
     * 新增和编辑请求转换
     * @param saveReq
     * @return
     */
    public abstract QualitySelfParamDefine mapSelfParamDefine(QualitySelfParamDefineSaveReq saveReq);

    /**
     * 转换为响应结果
     * @param paramDefine
     * @return
     */
    public abstract QualitySelfParamDefineResp mapSelfParamDefineResp(QualitySelfParamDefine paramDefine);
}
