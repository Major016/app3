package cn.caijiajia.collectioncore.config.structmap.aidecision;

import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionApiLogBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.DecisionApiLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * DecisionApiLog 对象转换器
 * <p>
 * 负责在 POJO（infrastructure 层）和 BO（domain 层）之间进行转换。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class DecisionApiLogStructMapper {

    /**
     * POJO → BO
     */
    public abstract DecisionApiLogBo toBo(DecisionApiLog pojo);

    /**
     * BO → POJO
     */
    public abstract DecisionApiLog toPojo(DecisionApiLogBo bo);

    /**
     * POJO 列表 → BO 列表
     */
    public abstract List<DecisionApiLogBo> toBoList(List<DecisionApiLog> pojoList);
}
