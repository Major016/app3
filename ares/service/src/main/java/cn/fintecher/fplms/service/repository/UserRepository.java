package cn.fintecher.fplms.service.repository;

import cn.fintecher.fplms.common.enums.ProfessionalStatus;
import cn.fintecher.fplms.entity.managentment.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.querydsl.QuerydslPredicateExecutor;
import org.springframework.data.repository.query.Param;

import java.util.*;

/**
 * @Author: qijigui
 * @Date: 2018-09-04 10:59
 * @Description:
 */
public interface UserRepository extends JpaRepository<User, Long>, QuerydslPredicateExecutor<User> {

    boolean existsByUserName(String userName);

    boolean existsByEmployeeNumber(String employeeNumber);

    /**
     * 根据工号+用户名查询
     *
     * @param employeeNumber 工号
     * @param userName       用户名哈
     * @return User
     */
    @Query(value = "select * from plc_user " +
            "where employee_number = ?1 and user_name = ?2 limit 0,1", nativeQuery = true)
    User queryByUserNameAndEmployeeNumber(String employeeNumber, String userName);

    /**
     * 根据用户名查询
     *
     * @param userName 用户名
     * @return List<User>
     */
    @Query(value = "select * from plc_user where user_name = ?1", nativeQuery = true)
    List<User> queryByUserName(String userName);

    /**
     * 根据工号查询
     *
     * @param employeeNumber 工号
     * @return List<User>
     */
    @Query(value = "select * from plc_user where employee_number = ?1", nativeQuery = true)
    List<User> queryByEmployeeNumber(String employeeNumber);

    /**
     * 根据工号查询简单信息
     *
     * @param employeeNumberList 工号
     * @return List<Map < String, String>>
     */
    @Query(value = "select id, employee_number as employeeNumber, dept_id as deptId from plc_user where employee_number in ?1", nativeQuery = true)
    List<Map<String, String>> querySimpleByEmployeeNumber(List<String> employeeNumberList);

    /**
     * 根据工号、用户名查询
     *
     * @param employeeNumber 工号
     * @param userName       用户名
     * @return List<User>
     */
    @Query(value = "select * from plc_user where employee_number = ?1 or user_name = ?2", nativeQuery = true)
    List<User> queryByEmployeeNumberOrUserName(String employeeNumber, String userName);

    @Query(value = "select count(0) from plc_user " +
            "where employee_number = (?1) and id not in (?2) and is_del = 1", nativeQuery = true)
    int countByEmployeeNumberAndNotId(String employeeNumber, Long id);

    @Query(value = "select id  from plc_user  where  user_name = ?1 and is_del = 1",nativeQuery = true)
    Long findUserIdByUserName(String userName);

    @Query(value = "select count(1)  from plc_user  where  user_name = ?1 and  user_status='DIMISSION'",nativeQuery = true)
    Long findstatusByUserName(String userName);

    @Query(value = "select id  from plc_user  where  dept_id = ?1 and is_del = 1",nativeQuery = true)
    List<Long> findIdByDeptId(Long id);

    @Query(value = "select real_name  from plc_user  where  id = ?1 ",nativeQuery = true)
    String findUserNameById(String id);

    @Query(value = "select user_name  from plc_user  where  id = ?1 ",nativeQuery = true)
    String queryUserNameById(String id);

    /**
     * 根据用户Id&用户名查询
     *
     * @param userIdList   userIdList
     * @param realNameList realNameList
     * @return List<Map < String, String>>
     */
    @Query(value = "select id as id, user_name as userName, dept_id as deptId " +
            "from plc_user where id in ?1 and real_name in ?2 ", nativeQuery = true)
    List<Map<String, String>> queryByIdAndRealNameList(List<Long> userIdList, List<String> realNameList);

    /**
     * 根据用户真实名查询
     *
     * @param realNameList realNameList
     * @return List<Map < String, String>>
     */
    @Query(value = "select id as id, user_name as userName, dept_id as deptId " +
            "from plc_user where real_name in ?1 ", nativeQuery = true)
    List<Map<String, String>> queryByRealNameList( List<String> realNameList);


    /**
     * 根据用户Id查询
     *
     * @param userNameList userNameList
     * @return List<Map < String, String>>
     */
    @Query(value = "select user_name as userName, real_name as realName " +
            "from plc_user where user_name in ?1 ", nativeQuery = true)
    List<Map<String, String>> queryByUserNameList(List<String> userNameList);

    List<User> findByUserNameAndUserStatus(String userName, ProfessionalStatus userStatus);

    List<User> findByUserName(String userName);
    @Query(value = "select id FROM plc_user WHERE  dept_id in (?1) and user_status = 'ONTHEJOB' and is_del = ?2 ", nativeQuery = true)
    List<Long> findByDeptIdAndUserStatusAndIsDel(List<Long> subDepartmentsId, int i);

    User findByUserNameAndIsDel(String userName,int isDel);

    @Query(value = "select user_id from plc_user_role where role_id in (?1) ",nativeQuery = true)
    List<Long> selectUserIdByRoleId(List<Long> roleIdList);

    //获取当前用户下的所有角色
    @Query(value = "select role_id from plc_user_role where  user_id in (?1) ",nativeQuery = true)
    List<Long> selectRoleIdByUserId(List<Long> userId);

    @Query(value ="select id\n" +
            "      ,employee_number as staffNumber\n" +
            "      ,user_name as staffUserName\n" +
            "      ,real_name as staffRealName\n" +
            "from  plc_user \n" +
            "where is_del=1 ",nativeQuery = true)
    List<Map<String,Object>> findBaseInfo();

    @Query(value ="select id\n" +
            "      ,employee_number as staffNumber\n" +
            "      ,user_name as staffUserName\n" +
            "      ,real_name as staffRealName\n" +
            "from  plc_user \n" +
            "where is_del=1 and user_name like %:userName%  order by user_name desc limit 100 ", nativeQuery = true)
    List<Map<String,Object>> getUserListByUserName(@Param("userName") String userName);

    @Query(value = "select user_name\n" +
            "from plc_user\n" +
            "where is_del=1\n" +
            "and if(:employeeNumber is not null ,employee_number like %:employeeNumber%,1=1)\n" +
            "and if(:userName is not null , user_name like %:userName% ,1=1)\n" +
            "and if(:realName is not null, real_name like %:realName%,1=1)" ,nativeQuery = true)
    List<String> findUserNamesByCondition(@Param("employeeNumber") String employeeNumber,
                                          @Param("realName") String realName,
                                          @Param("userName") String userName);

    @Query(value = "select * from plc_user where dept_id =(select id from plc_department where dept_code=?1) ",nativeQuery = true)
    List<User> queryUserByDeptCode(String deptCode);

    @Query(value = "select b.id from plc_department a left join plc_user b on a.dept_owner_user_name = b.user_name where a.id =?1 ",nativeQuery = true)
    List<Long> findUserBySub(Long deptId);

    @Query(value = "select dept_id from  plc_user   where id =?1",nativeQuery = true)
    Long findDeptByUser(Long userId);

    @Query(value = "select * FROM plc_user WHERE  dept_id in (?1) and is_del = ?2 ", nativeQuery = true)
    List<User> findUsersByDeptCode(List<Long> subDepartmentsId, int i);

    @Query(value = "select a.user_name from plc_user a left join plc_user_agent_record b on a.employee_number =b.employee_number where b.agent_id =?1  and b.delete_status ='0' and b.created_at <= ?2 order by b.created_at desc limit 1", nativeQuery = true)
    String findUserNameByAgent(String agentId, Date createAt);

    /**
     * 根据机构Id查询
     *
     * @param deptIds deptIds
     * @return List<Long>
     */
    @Query(value = "select id from  plc_user  where dept_id in (?1) ",nativeQuery = true)
    List<Long> findAllUsers(Collection<Long> deptIds);

    /**
     * 根据用户名查询未被删除的用户
     *
     * @param deptOwnerUserName 用户名称
     * @param isAdmin 是否管理员
     * @param isDel 是否删除
     * @return User
     */
    User findByUserNameAndIsAdminAndIsDel(String deptOwnerUserName, int isAdmin, int isDel);

    /**
     * 根据用户名查询未被删除的用户
     *
     * @param userName 用户名称
     * @return User
     */
    @Query(value = "select * from plc_user where user_name = ?1 and is_del = 1 limit 0,1", nativeQuery = true)
    User findOneByUserName(String userName);

    @Query(value = "select employee_number from plc_user where id = ?1", nativeQuery = true)
    String findEmployeeNumberById(Long userId);

    List<User> findByIdIn(List<Long> ids);

    /**
     * 根据用户Id查询
     *
     * @param userIdList userIdList
     * @return List<String>
     */
    @Query(value = "select user_name from  plc_user  where id in (?1) ", nativeQuery = true)
    List<String> queryUserNameByUserId(List<Long> userIdList);

    User findByRealName(String realName);


    @Query(value = " select * from plc_user where dept_id = ?1 and is_admin = ?2 ", nativeQuery = true)
    List<User> findByDeptIdAndIDAdming(Long deptId, Integer isAdmin);



    @Query(value = "select u.* from plc_user u " +
            "inner join plc_department d on u.user_name = d.dept_owner_user_name  " +
            "where d. id = ?1 ", nativeQuery = true)
    User findDeptOwnerBydeptId(Long deptId);

    /**
     * findUserNameByLongId
     * @param id
     * @return
     */
    @Query(value = "select user_name  from plc_user  where  id = ?1 ",nativeQuery = true)
    String findUserNameByLongId(Long id);

    /**
     * 根据用户名查询
     *
     * @param userNameList 用户名
     * @return int
     */
    @Query(value = "select id as id, user_name as userName, user_status as userStatus " +
            "from plc_user where user_name in (?1)", nativeQuery = true)
    List<Object[]> findSimpleByUserName(List<String> userNameList);

    /**
     * 根据用户名查询
     *
     * @param userNameList 用户名
     * @return int
     */
    @Query(value = "select u.id, u.user_name as userName, u.real_name as realName, u.dept_id as deptId, " +
            "d.dept_code, d.dept_name, u.proportion as proportion " +
            "from plc_user u " +
            "left join plc_department d on u.dept_id = d.id " +
            "where u.user_name in (?1)", nativeQuery = true)
    List<Object[]> findAllotSimpleByUserName(List<String> userNameList);

    /**
     * 根据用户Id，查询职场名称
     *
     * @param userId 用户Id
     * @return String
     */
    @Query(value = "select job_market from plc_user where id = ?1 limit 1", nativeQuery = true)
    String selectJobMarketByUserId(Long userId);

    /**
     * 根据用户名查询在职用户id
     * @param userName  userName
     * @return Long
     */
    @Query(value = "select * from plc_user  where  user_name = ?1 and user_status = 'ONTHEJOB' and is_del = 1 limit 0,1",nativeQuery = true)
    User findOnJobUserByUserName(String userName);

    /**
     * 根据用户Id查询
     *
     * @param userIdList userIdList
     * @return List<String>
     */
    @Query(value = "select user_name from  plc_user  where id in (?1) and user_status = 'ONTHEJOB' and is_del = 1", nativeQuery = true)
    List<String> queryUserNameByUserIdAndOnJobUser(List<Long> userIdList);

    /**
     * 根据机构Id查询用户名
     *
     * @param deptIds deptIds
     * @return List<String>
     */
    @Query(value = "select user_name from  plc_user  where dept_id in (?1) and user_status = 'ONTHEJOB' and is_del = 1",nativeQuery = true)
    List<String> findUserNameByDeptIdsAndOnJobUser(Collection<Long> deptIds);

    /**
     * 根据用户名列表批量查询用户
     * Batch query users by username list
     *
     * @param userNames 用户名列表
     * @return List<User>
     */
    @Query(value = "select * from plc_user where user_name in (?1) and is_del = 1", nativeQuery = true)
    List<User> findByUserNameIn(List<String> userNames);

}
