package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.entity.managentment.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 11:31
 * @Description:
 */
public interface DepartmentRepository extends JpaRepository<Department, Long>, QuerydslPredicateExecutor<Department> {
    Department findByDeptName(String deptId);

    @Query(value = "select * from plc_department where id =(select dept_id from plc_user where id=?1) ",nativeQuery = true)
    List<Department> queryDepartmentsByUserId(String userId);

    @Query(value = "select * from plc_department where dept_type = ?1 ",nativeQuery = true)
    List<Department> queryDepartmentsByDeptType(String deptType);

    @Query(value = "select id,dept_code,dept_name,dept_status,dept_type,parent_id,description,operator_id,operator_real_name,operator_code,created_at,updated_at,dept_owner_user_name,dept_owner_real_name from plc_department where plc_department.parent_id is null", nativeQuery = true)
    List<Department> findIsNullByParents();

    /**
     * @param deptCode
     * @return
     */
    @Query(value = "select id,dept_code,dept_name,dept_status,dept_type,parent_id,description,operator_id,operator_real_name,operator_code,created_at,updated_at,dept_owner_user_name,dept_owner_real_name from plc_department where dept_status = 'ENABLED' and dept_code = :deptCode", nativeQuery = true)
    Department getCodeByDepartment( @Param("deptCode") String deptCode);

    /**
     * 住上--父级
     * 往下--子级（2级）不包括当前级、第三及后面级
     * @param parentCode
     * @return
     */
    @Query(value = "select id,dept_code,dept_name,dept_status,dept_type,parent_id,description,operator_id,operator_real_name,operator_code,created_at,updated_at,dept_owner_user_name,dept_owner_real_name from plc_department where parent_id = (select id from plc_department where dept_status = 'ENABLED' and dept_code = :parentCode)", nativeQuery = true)
    List<Department> getDepartCodeBySubDepartments( @Param("parentCode") String parentCode);

    @Query(value = "select id from plc_department where parent_id = (select id from plc_department where dept_status = 'ENABLED' and id = :id)", nativeQuery = true)
    List<Long> getIdBySubDepartments(@Param("id") Long id);

    @Query(value = "select id,dept_code,dept_name,dept_status,dept_type,parent_id,description,operator_id,operator_real_name,operator_code,created_at,updated_at,dept_owner_user_name,dept_owner_real_name from plc_department where dept_status = 'ENABLED' and id = :id", nativeQuery = true)
    Department findDepartmentById(@Param("id") Long id);

    @Query(value = "select dept_owner_user_name from plc_department where dept_code = :deptCode", nativeQuery = true)
    String findByDeptCode(@Param("deptCode") String deptCode);

    @Query(value = "select id,dept_code,dept_name,dept_status,dept_type,parent_id,description,operator_id,operator_real_name,operator_code,created_at,updated_at,dept_owner_user_name,dept_owner_real_name from plc_department where dept_owner_user_name = ?1 ", nativeQuery = true)
    List<Department> findOwnerByUserName(String userName);

    /**
     * 根据用户名查询机构Id
     *
     * @param userName 用户名
     * @return List<Long>
     */
    @Query(value = "select id from plc_department where dept_owner_user_name = ?1 and dept_status = 'ENABLED'",
            nativeQuery = true)
    List<Long> queryIdByUserName(String userName);

    /**
     * 根据id查询去重后的机构负责人用户名
     *
     * @param idList idList
     * @return List<String>
     */
    @Query(value = "select distinct dept_owner_user_name from plc_department where id in ?1", nativeQuery = true)
    List<String> queryDeptOwnerUserNameById(List<Long> idList);

    /**
     * 根据id查询去重后的机构负责人用户名
     *
     * @param id id
     * @return String
     */
    @Query(value = "select dept_owner_user_name from plc_department where id = ?1", nativeQuery = true)
    String queryDeptOwnerUserNameById(Long id);

    /**
     * 根据id、机构类型查询
     *
     * @param idList   idList
     * @param deptType deptType
     * @return List<Long>
     */
    @Query(value = "select id from plc_department where id in ?1 and dept_type = ?2", nativeQuery = true)
    List<Long> queryIdByIdAndDeptType(List<Long> idList, String deptType);

    /**
     * 根据Id查询
     *
     * @param ids ids
     * @return List<Department>
     */
    @Query(value = "select * from plc_department where id in ?1 ",nativeQuery = true)
    List<Department> queryDepartmentsByIds(Collection<Long> ids);

    /**
     * 查询所有数据，后续机构数缓存完善时，需改造
     *
     * @return List<Map < String, Object>>
     */
    @Query(value = "select id, dept_code, dept_name, dept_status, dept_type, parent_id, description, dept_owner_user_name" +
            " from plc_department limit 10000", nativeQuery = true)
    List<Map<String, String>> queryAllByLimit();

    /**
     * 根据机构名称查询Id
     *
     * @param deptName 机构名称
     * @return Long 机构Id
     */
    @Query(value = "select id from plc_department where dept_name = ?1 limit 0,1", nativeQuery = true)
    Long queryDeptIdByDeptName(String deptName);

    /**
     * 根据机构负责人查询
     *
     * @param deptOwnerUserName deptOwnerUserName
     * @return List<Department>
     */
    @Query(value = "select count(*) from plc_department where dept_owner_user_name = ?", nativeQuery = true)
    int countByDeptOwnerUserName(String deptOwnerUserName);
}
