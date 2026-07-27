package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcViolationLevel;
import cn.caijiajia.aresjob.model.PlcViolationLevelBo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

/**
 * ViolationConverter
 *
 * @author qiumingli
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ViolationConverter {

    /**
     * toPlcUserChangeLog
     *
     * @param bo PlcViolationLevelBo
     * @return PlcViolationLevel
     */
    PlcViolationLevel toPlcViolationLevel(PlcViolationLevelBo bo);
}
