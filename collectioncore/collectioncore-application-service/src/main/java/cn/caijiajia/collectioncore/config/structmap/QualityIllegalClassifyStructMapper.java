package cn.caijiajia.collectioncore.config.structmap;


import cn.caijiajia.collectioncore.common.req.QualityIllegalClassifySaveReq;
import cn.caijiajia.collectioncore.common.vo.QualityIllegalClassifyVo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.quality.QualityIllegalClassifyDefine;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class QualityIllegalClassifyStructMapper {

    /**
     * 新增和编辑请求转换
     * @param illegalClassifySaveReq
     * @return
     */
    public abstract QualityIllegalClassifyDefine mapIllegalClassifyDefine(QualityIllegalClassifySaveReq illegalClassifySaveReq);

    /**
     * 查询详情结果转换
     * @param classifyDefine
     * @return
     */
    public abstract QualityIllegalClassifyVo mapIllegalClassifyVo(QualityIllegalClassifyDefine classifyDefine);
}
