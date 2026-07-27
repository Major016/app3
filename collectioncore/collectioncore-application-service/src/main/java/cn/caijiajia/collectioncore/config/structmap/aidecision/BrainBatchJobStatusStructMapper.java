package cn.caijiajia.collectioncore.config.structmap.aidecision;

import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import cn.caijiajia.collectioncore.domain.bo.aidecision.BrainBatchJobStatusBo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aidecision.BrainBatchJobStatus;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

/**
 * 大脑批次 Job 执行状态转换器
 *
 * @author claude
 * @date 2026/05/24
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class BrainBatchJobStatusStructMapper {

    public abstract BrainBatchJobStatusBo toBo(BrainBatchJobStatus pojo);

    public abstract BrainBatchJobStatus toPojo(BrainBatchJobStatusBo bo);

    public abstract List<BrainBatchJobStatusBo> toBoList(List<BrainBatchJobStatus> pojoList);
}
