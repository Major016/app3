package cn.caijiajia.collectioncore.config.structmap.cycle;

import cn.caijiajia.collectioncore.config.structmap.BaseStructMapper;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;

/**
 * @description
 * @author  liuxiang
 * @date: 2022-04-01 22:56:19
 */
@Mapper(componentModel = "spring", uses = BaseStructMapper.class, nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public abstract class QualityCallbackLogStructMapper {

}
