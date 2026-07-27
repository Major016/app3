package cn.caijiajia.collectioncore.config.structmap.aidecision;

import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.DecisionCallbackLogBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.DecisionCallbackLog;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * DecisionCallbackLog 对象转换器
 * <p>
 * 负责在 POJO（infrastructure 层）和 BO（domain 层）之间进行转换。
 * </p>
 *
 * @author claude
 * @date 2026/05/09
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class DecisionCallbackLogStructMapper {

    /**
     * POJO → BO
     */
    public abstract DecisionCallbackLogBo toBo(DecisionCallbackLog pojo);

    /**
     * BO → POJO
     */
    public abstract DecisionCallbackLog toPojo(DecisionCallbackLogBo bo);

    /**
     * POJO 列表 → BO 列表
     */
    public abstract List<DecisionCallbackLogBo> toBoList(List<DecisionCallbackLog> pojoList);
}
