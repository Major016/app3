package cn.caijiajia.aresplus.infrastructure.mapper;

import cn.caijiajia.aresplus.domain.bo.user.DeptUserCountBO;
import cn.caijiajia.aresplus.domain.bo.user.UserManageListBo;
import cn.caijiajia.aresplus.domain.bo.user.UserSimpleListBo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.aresplus.infrastructure.pojo.UsersByDistributeQuery;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.List;
import java.util.Set;

@Mapper
@Component
public interface PlcUserMapper extends BaseMapper<PlcUser> {

    List<String> selectUserNamesByDeptIds(@Param("deptIds") Collection<Long> deptIds);

    List<Long> findByDeptIdAndUserStatusAndIsDel(@Param("subDepartmentsId") List<Long> subDepartmentsId,
                                                 @Param("index") int index);

    @Select(value = "select id  from plc_user  where  user_name = #{userName} and is_del = 1")
    Long findUserIdByUserName(@Param("userName") String userName);

    List<Long> findOfflineStatusFromUsers(@Param("userIds") List<Long> userIds);

    @Select(value = "select real_name  from plc_user  where id = #{userId} ")
    String queryRealNameByUserId(@Param("userId") Long userId);

    /**
     * 根据用户Id查询用户名
     *
     * @param userId 用户Id
     * @return String
     */
    String queryUserNameByUserId(@Param("userId") Long userId);

    List<String> queryUserNameByUserIdAndIsNotDel(@Param("userIds") List<Long> userIds);

    List<String> queryRealNameByUserIdAndIsNotDel(@Param("userIds") List<Long> userIds);

    @Select(value = "select field_value  from plc_user_field  where field_code= 'module' and user_id = #{userId} limit 1")
    String findModelByUserId(@Param("userId") Long userId);

    @Select(value = "select b.role_name\n" +
            "from plc_user_role a\n" +
            "inner join plc_role b\n" +
            "on a.role_id =b.id \n" +
            "where a.user_id = #{userId} \n" +
            "and b.role_status='ENABLED'\n")
    List<String> findAllRoleNameByUserId(@Param("userId") Long userId);

    @Select(value = "select role_id from plc_user_role where user_id= #{userId}" )
    List<Long> findAllRoleIdByUserId(@Param("userId") Long userId);

    @Select(value = "select concat(b.rule_code,\"-\",b.rule_name)\n" +
            "from plc_handle a\n" +
            "inner join plc_rule_code b\n" +
            "on a.rule_id = b.id\n" +
            "where a.user_id = #{userId}\n" +
            "and b.status='ENABLED'")
    List<String> findAllRuleCodeIdByUserId(@Param("userId") Long userId);

    @Select(value = "select `id`,`real_name` as realName,`user_name` userName,`employee_number` ,`case_switch`,`proportion` ,`password` ,`phone`,`user_email`,`user_status` ,`is_admin`,`dept_id`,`created_at` ,`updated_at` ,`operator_id` ,`operator_real_name` ,`entry_time` ,`user_type` ,`job_market` ,`is_del`,`dept_change_date`,`case_discount` ,`user_uid` ,`dept`,`call_assist_type`  from plc_user where id= #{id}" )
    PlcUser findById(@Param("id") Long id);

    /**
     * 根据真实姓名查询用户信息
     *
     * @param realName 姓名
     * @return PlcUser
     */
    PlcUser findByRealName(@Param("realName") String realName);

    /**
     * 根据用户姓名查询用户Id
     *
     * @param realName 姓名
     * @return Long
     */
    Long findUserIdByRealName(@Param("realName") String realName);

    /**
     * 根据真实姓名模糊查询管理员Id
     *
     * @param realName 姓名
     * @return List<Long>
     */
    List<Long> selectAdminDeptIdByRealNameLike(@Param("realName") String realName);

    /**
     * 根据真实姓名模糊查询用户Id
     *
     * @param realName 姓名
     * @return List<Long>
     */
    List<Long> selectUserIdByRealName(@Param("realName") String realName);

    /**
     * 根据操作员Id查询真实姓名
     * @param operator 操作员Id
     * @return String
     */
    String getRealNameByid(@Param("operator")Long operator);

    /**
     * 根据Id集合查询用户信息
     *
     * @param idList idList
     * @return List<PlcUser>
     */
    List<PlcUser> findByIds(@Param("idList") List<Long> idList);

    /**
     * 查询简要信息
     *
     * @param idList idList
     * @return List<PlcUser>
     */
    List<PlcUser> findSimpleByIds(@Param("idList") Collection<Long> idList);

    /**
     * 根据用户名查询用户Id
     *
     * @param userName userName
     * @return String
     */
    String getUidByUserName(@Param("userName") String userName);

    /**
     * 根据机构Id，查询机构负责人用户Id
     *
     * @param deptId deptId
     * @return String
     */
    String getUidByDeptOwnerUserName(@Param("deptId") Long deptId);

    /**
     * 根据机构Id，查询所有用户Id
     *
     * @param deptIdList deptIdList
     * @return List<Long>
     */
    List<Long> selectUserIdByDeptId(@Param("deptIdList") Collection<Long> deptIdList);

    /**
     * 根据用户Id，查询上级领导信息
     *
     * @param userId userId
     * @return PlcUser
     */
    PlcUser getLeaderByUserId(@Param("userId") Long userId);

    /**
     * 根据角色Id集合，查询所有用户Id
     *
     * @param roleIdList roleIdList
     * @return List<Long>
     */
    List<Long> selectUserIdByRoleIdList(@Param("roleIdList") List<Long> roleIdList);

    /**
     * 根据角色Id集合，查询所有用户Id
     *
     * @param roleIdList roleIdList
     * @return List<Long>
     */
    List<Long> selectUserIdByRoleIdListAndDeptIdList(@Param("roleIdList") List<Long> roleIdList, @Param("deptIdList") List<Long> deptIdList);

    /**
     * 根据用户名查询用户信息
     *
     * @param userName userName
     * @return PlcUser
     */
    PlcUser findByUserName(@Param("userName") String userName);

    /**
     * 分页查询用户信息
     *
     * @param query query
     * @return List<PlcUser>
     */
    List<PlcUser> getAllUsersByDistribute(UsersByDistributeQuery query);

    /**
     * 根据主键修改数据
     *
     * @param record record
     * @return int
     */
    int updateById(PlcUser record);

    /**
     * 根据机构统计人数
     *
     * @return List<DeptUserCountBO>
     */
    List<DeptUserCountBO> countByDeptId();

    /**
     * 根据资源Id查询用户Id
     *
     * @param resourceId 资源Id
     * @return List<Long>
     */
    List<Long> findByUserResourceId(@Param("resourceId") Long resourceId);

    /**
     * 根据资源Id、机构Id查询用户Id
     *
     * @param resourceId 资源Id
     * @param deptId     deptId
     * @return List<Long>
     */
    List<Long> findByUserResourceIdAndDeptId(@Param("resourceId") Long resourceId, @Param("deptId") Long deptId);
    /**
     * 根据真实姓名模糊查询
     * @param realNameLike realNameLike
     * @return List<PlcUser>
     */
    @Select(value = "select user_name as userName,real_name as realName  from plc_user where real_name like #{realNameLike} and is_del=1 and user_status = 'ONTHEJOB' limit 100 ")
    List<PlcUser> getUserNamesByRealNameLike(@Param("realNameLike") String realNameLike);

    /**
     * 根据真实姓名批量查询
     * @param userNameList userNameList
     * @return List<PlcUser>
     */
    List<PlcUser> getRealNameListByUserName(@Param("userNameList")List<String> userNameList);

    /**
     * 根据用户ID集合及分案开关查询所有用户
     * @param idList idList
     * @param caseSwitch 分案开关
     * @return
     */
    List<PlcUser> selectAllMedUserByAllocating(@Param("idList") List<Long> idList, @Param("caseSwitch") String caseSwitch);

    /**
     * 根据id统计
     *
     * @param id id
     * @return int
     */
    int countById(@Param("id") Long id);

    /**
     * 根据机构id和资源id查询用户id
     *
     * @param leavesDeptIdList leavesDeptIdList
     * @param resourceId       resourceId
     * @return Set<Long>
     */
    Set<Long> selectUserIdByDeptIdAndUserResourceId(@Param("deptIdList") List<Long> leavesDeptIdList, @Param("resourceId") Long resourceId);

    /**
     * 根据多个机构id集合查询机构负责人
     * @param deptIds deptIds
     * @return Long
     */
    Long selectDeptOwnerIdByDeptIds(@Param("deptIds") List<Long> deptIds);

    /**
     * 根据userId获取姓名
     *
     * @param userIdList 用户Id
     * @return List<PlcUser>
     */
    List<PlcUser> selectRealNameByUserId(@Param("userIdList") List<Long> userIdList);

    /**
     * 根据userId和类型再查询
     * @param userIdList userIdList
     * @param userType userType
     * @return List<Long>
     */
    List<Long> findByUserIdAndUserType(@Param("userIdList")List<Long> userIdList, @Param("userType")String userType);

    /**
     * 根据内部员工id查询工作地址
     * @param innerUserStaffId innerUserStaffId
     * @return 工作地址
     */
    String selectMarketByInnerUserStaffId(@Param("innerUserStaffId") String innerUserStaffId);

    /**
     * 根据UserId查询deptId
     *
     * @param userId userId
     * @return Long
     */
    Long selectDeptIdByUserId(@Param("userId") Long userId);

    /**
     * 根据资源Id和角色Id查询用户Id
     * @param resourceId resourceId
     * @param roleId roleId
     * @return List<Long>
     */
    List<Long> findByUserResourceIdAndRoleId(@Param("resourceId") Long resourceId, @Param("roleId") Long roleId);

    /**
     * 根据userName查询loginWay
     *
     * @param userName userName
     * @return String
     */
    String selectLoginWayByUserName(@Param("userName") String userName);

    /**
     * 解锁用户
     *
     * @param userId        userId
     * @param accountStatus accountStatus
     * @return int
     */
    int unlockUserById(@Param("userId") Long userId, @Param("accountStatus") String accountStatus);

    /**
     * 更新用户状态
     *
     * @param userIdList    userIdList
     * @param accountStatus accountStatus
     * @return int
     */
    int updateAccountStatusByUserId(@Param("userIdList") List<Long> userIdList, @Param("accountStatus") String accountStatus);

    /**
     * 获取用户简单信息列表
     * @param param param
     * @return List<PlcUser>
     */
    List<PlcUser> getUserSimpleList(@Param("param") UserSimpleListBo param);

    /**
     * 获取用户列表
     * @param param param
     * @return List<PlcUser>
     */
    List<PlcUser> getMedUserList(@Param("param")UserManageListBo param);

    /**
     * 根据用户Id查询租户
     * @param id id
     * @return List<String>
     */
    List<String> selectTenantByUserId(@Param("id") Long id);
}