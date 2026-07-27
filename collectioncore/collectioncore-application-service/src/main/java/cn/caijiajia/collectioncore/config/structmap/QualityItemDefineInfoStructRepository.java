package cn.caijiajia.collectioncore.config.structmap;

import cn.caijiajia.collectioncore.common.req.QualityIllegalItemSaveReq;
import cn.caijiajia.collectioncore.common.req.QualityItemDefineSaveReq;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalItemDefine;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @author wdy
 * @date 2022-02-14
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class QualityItemDefineInfoStructRepository {

    /**
     * 新增和编辑请求转换
     * @param illegalItemSaveReq
     * @return
     */
    public abstract QualityIllegalItemDefine mapIllegalItemDefine(QualityItemDefineSaveReq illegalItemSaveReq);

}
