package cn.caijiajia.aresplus.application.converter.system;

import cn.caijiajia.aresplus.dto.vo.system.ResourceVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcResource;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * ResourceConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ResourceConverter {

    /**
     * toResourceVO
     *
     * @param plcResourceList plcResourceList
     * @return List<ResourceVO>
     */
    List<ResourceVO> toResourceVO(List<PlcResource> plcResourceList);

}
