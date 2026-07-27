package cn.caijiajia.collectioncore.config.structmap;


import cn.caijiajia.collectioncore.common.req.QualityIllegalItemQueryReq;
import cn.caijiajia.collectioncore.common.req.QualityIllegalItemSaveReq;
import cn.caijiajia.collectioncore.common.resp.QualityIllegalItemResp;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class QualityIllegalItemStructMapper {

    /**
     * 查询请求转换
     * @param itemQueryReq
     * @return
     */
    public abstract QualityIllegalItemDefine mapIllegalItemDefine(QualityIllegalItemQueryReq itemQueryReq);

    /**
     * 新增和编辑请求转换
     * @param illegalItemSaveReq
     * @return
     */
    public abstract QualityIllegalItemDefine mapIllegalItemDefine(QualityIllegalItemSaveReq illegalItemSaveReq);

    /**
     * 转换为响应结果
     * @param illegalItemDefine
     * @return
     */
    public abstract QualityIllegalItemResp mapIllegalItemResp(QualityIllegalItemDefine illegalItemDefine);
}
