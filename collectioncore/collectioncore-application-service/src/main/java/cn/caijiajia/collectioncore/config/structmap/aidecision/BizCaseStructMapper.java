package cn.caijiajia.collectioncore.config.structmap.aidecision;

import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BizCaseBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BizCase;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * BizCase 对象转换器
 * <p>
 * 负责在 POJO（infrastructure 层）和 BO（domain 层）之间进行转换。
 * </p>
 *
 * @author dengyuanshuai
 * @date 2026/05/19
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class BizCaseStructMapper {

    /**
     * POJO → BO
     */
    public abstract BizCaseBo toBo(BizCase pojo);

    /**
     * BO → POJO
     */
    public abstract BizCase toPojo(BizCaseBo bo);

    /**
     * POJO 列表 → BO 列表
     */
    public abstract List<BizCaseBo> toBoList(List<BizCase> pojoList);
}
