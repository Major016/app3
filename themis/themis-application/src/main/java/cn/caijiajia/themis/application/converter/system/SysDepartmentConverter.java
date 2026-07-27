package cn.caijiajia.themis.application.converter.system;

import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * The interface Sys department converter.
 *
 * @author Vinson
 * @description: 部门机构对象转换类
 * @date 2023 /9/18 10:14
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SysDepartmentConverter {

    /**
     * To department tree vo department tree vo.
     *
     * @param departmentVo the source
     * @return the department tree vo
     */
    DepartmentTreeVo toDepartmentTreeVo(DepartmentVo departmentVo);

    /**
     * toDepartmentTreeVo
     *
     * @param departmentVo departmentVo
     * @return List<DepartmentTreeVo>
     */
    List<DepartmentTreeVo> toDepartmentTreeVo(List<DepartmentVo> departmentVo);
}
