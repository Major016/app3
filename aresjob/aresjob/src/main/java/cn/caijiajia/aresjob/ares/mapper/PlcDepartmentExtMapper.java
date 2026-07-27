package cn.caijiajia.aresjob.ares.mapper;

import cn.caijiajia.aresjob.ares.domain.PlcDepartment;
import cn.caijiajia.collectionbase.resp.DepartmentTreeVo;
import org.apache.ibatis.annotations.Select;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PlcDepartmentExtMapper {

    /**
     * 住上--父级
     * 往下--子级（2级）不包括当前级、第三及后面级
     *
     * @param parentCode
     * @return
     */
    @Select({"select * from plc_department where parent_id = (select id from plc_department where dept_status = 'ENABLED' and dept_code = #{parentCode})"})
    List<PlcDepartment> getDepartCodeBySubDepartments(@Param("parentCode") String parentCode);

    /**
     * 查询需要的基本字段
     *
     * @return List<DepartmentTreeVo>
     */
    List<DepartmentTreeVo> selectSimpleAll();
}