package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.infrastructure.pojo.Department;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;

/**
* @author swordkarel
* @description 针对表【plc_department(机构信息)】的数据库操作Mapper
* @createDate 2023-04-23 14:57:06
* @Entity cn.caijiajia.aresplus.infrastructure.domain.PlcDepartment
*/
@Mapper
@Component
public interface PlcDepartmentMapper extends BaseMapper<Department> {

    /**
     * 住上--父级
     * 往下--子级（2级）不包括当前级、第三及后面级
     * @param parentCode
     * @return
     */
    @Select(value = "select id,dept_code,dept_name,dept_status,dept_type,parent_id,description,operator_id,operator_real_name,operator_code,created_at,updated_at,dept_owner_user_name,dept_owner_real_name from plc_department where parent_id = (select id from plc_department where dept_status = 'ENABLED' and dept_code = #{parentCode})")
    List<Department> getDepartCodeBySubDepartments(@Param("parentCode") String parentCode);

    @Select(value = "select id from plc_department where parent_id = (select id from plc_department where dept_status = 'ENABLED' and id = #{id})")
    List<Long> getIdBySubDepartments(@Param("id") Long id);

    /**
     * 根据机构负责人查询
     *
     * @param deptOwnerUserName deptOwnerUserName
     * @return List<Department>
     */
    List<Department> getByDeptOwnerUserName(@Param("deptOwnerUserName") String deptOwnerUserName);

    /**
     * 根据机构负责人统计
     *
     * @param deptOwnerUserName deptOwnerUserName
     * @return int
     */
    int countByDeptOwnerUserName(@Param("deptOwnerUserName") String deptOwnerUserName);

    @Select(value = "select d.dept_owner_real_name  " +
            "from plc_department d  " +
            "inner join plc_user u on d.id = u.dept_id " +
            "where u.id = #{userId} ")
    String getOwnerRealNameByUserId(@Param("userId") Long userId);

    /**
     * 根据ID，查询机构负责人用户名
     *
     * @param id id
     * @return String
     */
    String selectOwnerUserNameById(@Param("id") Long id);

    List<Long> selectDeptIdByRealNameLike(@Param("deptOwnerRealName") String deptOwnerRealName);

    List<Department> findByIdList(@Param("idList") List<Long> deptIdList);

    /**
     * 根据机构Code查询
     *
     * @param deptCode 机构Code
     * @return Long
     */
    Long selectIdByDeptCode(@Param("deptCode") String deptCode);

    /**
     * 根据用户ID查询机构名称
     *
     * @param userId 用户ID
     * @return String
     */
    @Select(value = "select pd.dept_name from plc_user pu left join plc_department pd on pd.id =  pu.dept_id where pu.id  = #{userId}")
    String selectDeptNameByUserId(@Param("userId") Long userId);

    /**
     * 根据id查询名称
     *
     * @param deptIds 机构id
     * @return List<Department>
     */
    List<Department> selectDeptNameByIds(@Param("deptIds") Collection<Long> deptIds);

    /**
     * 根据id查询名称
     *
     * @param deptId 机构id
     * @return String
     */
    String selectDeptNameById(@Param("deptId") Long deptId);
}




