package cn.caijiajia.aresplus.application.converter.system;

import cn.caijiajia.aresplus.dto.vo.system.RoleVO;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcRole;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * RoleConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleConverter {

    /**
     * toRoleVO
     *
     * @param plcRoleList List<PlcRole>
     * @return List<RoleVO>
     */
    List<RoleVO> toRoleVO(List<PlcRole> plcRoleList);

}
