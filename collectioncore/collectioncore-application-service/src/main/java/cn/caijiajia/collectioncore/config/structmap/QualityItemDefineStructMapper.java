package cn.caijiajia.collectioncore.config.structmap;


import cn.caijiajia.collectioncore.common.req.QualityItemDefineQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineSaveReq;
import cn.caijiajia.collectioncore.common.resp.QualityItemDefineResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityItemDefineInfo;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class QualityItemDefineStructMapper {

    /**
     * 查询请求转换
     * @param queryReq
     * @return
     */
    public abstract QualityItemDefineInfo mapItemDefine(QualityItemDefineQueryReq queryReq);

    /**
     * 新增和编辑请求转换
     * @param saveReq
     * @return
     */
    public abstract QualityItemDefineInfo mapItemDefine(QualityItemDefineSaveReq saveReq);

    /**
     * 转换为响应结果
     * @param paramDefine
     * @return
     */
    public abstract QualityItemDefineResp mapItemDefineResp(QualityItemDefineInfo paramDefine);
}
