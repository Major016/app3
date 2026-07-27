package cn.caijiajia.collectioncore.config.structmap.aidecision;

import cn.caijiajia.collectioncore.domain.bo.aidecision.ExecutionTimelineBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.ExecutionTimeline;
import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * ExecutionTimeline 对象转换器
 * <p>
 * 负责在 POJO（infrastructure 层）和 BO（domain 层）之间进行转换，
 * 保持各层对象解耦。
 * </p>
 *
 * @author claude
 * @date 2026/05/08
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class ExecutionTimelineStructMapper {

    /**
     * POJO → BO
     */
    public abstract ExecutionTimelineBo toBo(ExecutionTimeline pojo);

    /**
     * BO → POJO
     */
    public abstract ExecutionTimeline toPojo(ExecutionTimelineBo bo);

    /**
     * POJO 列表 → BO 列表
     */
    public abstract List<ExecutionTimelineBo> toBoList(List<ExecutionTimeline> pojoList);
}
