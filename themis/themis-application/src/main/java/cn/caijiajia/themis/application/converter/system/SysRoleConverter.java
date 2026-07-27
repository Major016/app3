package cn.caijiajia.themis.application.converter.system;

import cn.caijiajia.aresplus.dto.vo.system.RoleVO;
import cn.caijiajia.themis.domain.system.SysRoleBO;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * SysRoleConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SysRoleConverter {
    /**
     * SysRoleBO
     *
     * @param roleVOList roleVOList
     * @return SysRoleBO
     */
    List<SysRoleBO> toSysRoleBO(List<RoleVO> roleVOList);
}
