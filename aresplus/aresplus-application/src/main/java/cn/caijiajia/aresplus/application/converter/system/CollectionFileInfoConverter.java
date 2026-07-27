package cn.caijiajia.aresplus.application.converter.system;

import cn.caijiajia.aresplus.infrastructure.pojo.PlcCollectionFileInfo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;

/**
 * CollectionFileInfoConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CollectionFileInfoConverter {

    /**
     * toPlcCollectionFileInfo
     *
     * @param plcCollectionFileInfo plcCollectionFileInfo
     * @return PlcCollectionFileInfo
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    PlcCollectionFileInfo toPlcCollectionFileInfo(PlcCollectionFileInfo plcCollectionFileInfo);

}
