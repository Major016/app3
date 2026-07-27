package cn.caijiajia.aresjob.converter;

import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.ares.domain.PlcUserChangeLog;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * UserConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface UserConverter {

    /**
     * toPlcUserChangeLog
     *
     * @param plcUser plcUser
     * @return PlcUserChangeLog
     */
    @Mapping(target = "isDelete", source = "isDel")
    @Mapping(target = "userId", source = "id")
    PlcUserChangeLog toPlcUserChangeLog(PlcUser plcUser);
}
