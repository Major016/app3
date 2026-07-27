package cn.caijiajia.themis.application.converter.system;

import cn.caijiajia.aresplus.dto.vo.system.ResourceVO;
import cn.caijiajia.themis.domain.system.SysResourceBO;
import cn.caijiajia.themis.dto.resp.system.SysResourceResp;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * SysResourceConverter
 *
 * @author shijianpeng
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SysResourceConverter {
    /**
     * sysResourceBo2SysResourceResp
     *
     * @param sysResourceBO sysResourceBO
     * @return SysResourceResp
     */
    SysResourceResp sysResourceBo2SysResourceResp(SysResourceBO sysResourceBO);

    /***
     * toSysResourceBO
     *
     * @param resources resources
     * @return List<SysResourceBO>
     */
    List<SysResourceBO> resourceVO2SysResourceBO(List<ResourceVO> resources);
}
