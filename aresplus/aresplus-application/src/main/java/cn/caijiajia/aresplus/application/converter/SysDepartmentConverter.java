package cn.caijiajia.aresplus.application.converter;

import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import cn.caijiajia.collectionbase.resp.DepartmentVo;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;

/**
 * 部门机构对象转换类
 * @author Vinson
 * @description: 部门机构对象转换类
 * @date 2023/9/18 10:14
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface SysDepartmentConverter {
    /**
     * 将部门对象转换为部门树型结构Vo对象。
     *
     * @param source 表示原始的部门对象，类型为Department。
     * @return 返回转换后的部门树型结构Vo对象，类型为DepartmentTreeVo。
     */
    DepartmentTreeVo toDepartmentTreeVo(Department source);
    /**
     * 将部门树结构转换为部门Vo列表。
     *
     * @param departmentTreeVoList 部门树结构的列表，每个元素代表一个部门及其子部门的树状结构。
     * @return 转换后的部门Vo列表，每个元素代表一个平铺式的部门信息。
     */
    List<DepartmentVo> departmentTree2DepartmentVo(List<DepartmentTreeVo> departmentTreeVoList);

    /**
     * departmentTree2DepartmentVo
     *
     * @param departmentTreeVo departmentTreeVo
     * @return DepartmentVo
     */
    DepartmentVo departmentTree2DepartmentVo(DepartmentTreeVo departmentTreeVo);

}
