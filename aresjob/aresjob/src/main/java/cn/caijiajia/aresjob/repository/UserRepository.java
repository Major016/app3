package cn.caijiajia.aresjob.repository;


import cn.caijiajia.aresjob.ares.domain.PlcUser;
import cn.caijiajia.aresjob.ares.domain.PlcUserChangeLog;
import cn.caijiajia.aresjob.ares.domain.PlcUserField;
import cn.caijiajia.aresjob.ares.mapper.PlcUserChangeLogMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcUserFieldMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcUserMapper;
import cn.caijiajia.aresjob.converter.UserConverter;
import cn.caijiajia.aresjob.enums.ErrorResponseConstant;
import cn.caijiajia.aresjob.feign.idaas.vo.StaffInfo;
import cn.caijiajia.aresjob.model.InnerssoConfigDTO;
import cn.caijiajia.aresjob.util.DateUtils;
import cn.caijiajia.collectionbase.common.Constants;
import cn.caijiajia.collectionbase.enums.ProfessionalStatus;
import cn.caijiajia.collectionbase.enums.SwitchState;
import cn.caijiajia.collectionbase.enums.UserFieldCode;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * UserRepository
 *
 * @author shijianpeng
 */
@Slf4j
@Repository
public class UserRepository {
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private PlcUserFieldMapper userFieldMapper;
    @Resource
    private PlcUserChangeLogMapper plcUserChangeLogMapper;
    @Resource
    private DepartmentRepository departmentRepository;
    @Resource
    private UserFieldRepository userFieldRepository;
    @Resource
    private UserConverter userConverter;

    /**
     * 通过UserId 查询用户信息
     * @param userIdList
     * @return
     */
    public List<String> queryUserNameByUserId(List<Long> userIdList){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getId, userIdList);

        List<PlcUser> plcUserList = plcUserMapper.findAllByCondition(graphCondition);
        List<String> userList = plcUserList.stream().map(PlcUser::getUserName).collect(Collectors.toList());

        return userList;
    }

    public Long findUserIdByUserName(String userName){
        Long userIdByUserName = plcUserMapper.findUserIdByUserName(userName);
        return userIdByUserName;
    }

    public List<PlcUser> findByUserName(String userName){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andEqual(PlcUser::getUserName, userName);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    /**
     * 根据员工工号查询
     *
     * @param employeeNumber 员工工号
     * @return List<PlcUser>
     */
    public List<PlcUser> findByEmployeeNumber(String employeeNumber) {
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        condition.and().andEqual(PlcUser::getEmployeeNumber, employeeNumber);
        return plcUserMapper.findAllByCondition(condition);
    }

    /**
     * 检查用户是否存在
     * @param users
     * @return
     */
    public List<PlcUser> checkIfUserLegal(Set<String> users){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getUserName, users);
        graphCondition.and().andEqual(PlcUser::getIsDel, 1);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    public List<PlcUser> findByUserIdList(List<Long> userIds){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getId, userIds);
        graphCondition.and().andEqual(PlcUser::getIsDel, 1);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    /**
     * 根据UserId，更新用户信息
     * @param user
     * @param userId
     * @return
     */
    public Boolean updateById(PlcUser user, Long userId) {
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andEqual(PlcUser::getId, userId);

        int update = plcUserMapper.update(user, graphCondition);
        return update > 0;
    }

    /**
     * 根据 userId 查询用户信息
     * @param userId
     * @return
     */
    public PlcUser findUserInfoByUserId(Long userId){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andEqual(PlcUser::getId, userId);
        return plcUserMapper.findOne(graphCondition);
    }

    public Map<String, Long> mapUserByUserNameList(List<String> userNameList){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getUserName, userNameList);
        List<PlcUser> plcUsers = plcUserMapper.findAllByCondition(graphCondition);

        Map<String, Long> userNameMap = plcUsers.stream().collect(Collectors.toMap(PlcUser::getUserName, PlcUser::getId, (k1, k2) -> k1));
        return userNameMap;
    }

    public List<PlcUser> findByUserIdListAndDeptType(List<Long> userIds, String type) {
        if (!CollectionUtils.isEmpty(userIds)) {
            return plcUserMapper.findByUserIdListAndDeptType(userIds, type);
        }else {
            return Lists.newArrayList();
        }

    }

    public List<PlcUser> findByUserIdListAndUserStatus(List<Long> userIds, String userStatus) {
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getId, userIds).andEqual(PlcUser::getUserStatus, userStatus);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    /**
     * 根据UserUid，查询是否存在
     *
     * @param userUid      userUid
     * @param businessType 用户类型
     * @return boolean true 存在 false 不存在
     */
    public boolean existsByUserUid(String userUid, String businessType) {
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        condition.and().andEqual(PlcUser::getUserUid, userUid);
        condition.and().andEqual(PlcUser::getBusinessType, businessType);
        return plcUserMapper.countByCondition(condition) > 0;
    }

    /**
     * 根据UserUid，查询
     *
     * @param userUid userUid
     * @return PlcUser
     */
    public PlcUser findByUserUid(String userUid) {
        Condition<PlcUser> condition = new Condition<>(PlcUser.class);
        condition.and().andEqual(PlcUser::getUserUid, userUid);
        return plcUserMapper.findOne(condition);
    }

    /**
     * 创建用户
     *
     * @param plcUser          用户
     * @param plcUserChangeLog 用户变更记录
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void createUser(PlcUser plcUser, PlcUserChangeLog plcUserChangeLog) {
        // 用户
        plcUserMapper.insertSelective(plcUser);
        // 插入变更记录
        plcUserChangeLogMapper.insertSelective(plcUserChangeLog);
    }

    /**
     * 离职用户
     *
     * @param innerssoConfigDTO 北森员工信息同步配置
     * @param plcUser           用户
     * @param staffInfo         员工信息
     * @param updateDept        是否更新离职部门
     */
    @Transactional(rollbackFor = Exception.class, transactionManager = "transactionManager0")
    public void dimissionUser(InnerssoConfigDTO innerssoConfigDTO, PlcUser plcUser, StaffInfo staffInfo, boolean updateDept) {
        Long userId = plcUser.getId();
        // 更新用户
        PlcUser updatePlcUser = new PlcUser();
        updatePlcUser.setId(userId);
        // 更新用户状态
        updatePlcUser.setUserStatus(ProfessionalStatus.DIMISSION.name());
        // 关闭分案开关
        updatePlcUser.setCaseSwitch(SwitchState.CLOSE.name());
        // 分案系数清零
        updatePlcUser.setProportion(BigDecimal.ZERO);
        // 操作人相关
        updatePlcUser.setOperatorId(0L);
        updatePlcUser.setOperatorRealName(Constants.SYSTEM_JOB);
        // 离职更新部门
        if (updateDept) {
            // 离职部门
            Long departureDeptId = innerssoConfigDTO.getDepartureDeptId();
            if (departureDeptId == null) {
                log.error("innersso sync error,departureDeptId is null,departureDeptId：{}", departureDeptId);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_DEPARTURE_DEPTID_NOT_EXISTS_ERROR);
            }
            // 校验
            boolean isExists = departmentRepository.existsDepartmentById(departureDeptId);
            if (!isExists) {
                log.error("innersso sync error,dept is not exists,departureDeptId：{}", departureDeptId);
                throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, ErrorResponseConstant.INNER_SSO_DEPARTURE_DEPTID_NOT_EXISTS_ERROR);
            }
            // 离职才更新,若是权限到期操作不更新部门
            updatePlcUser.setDeptId(departureDeptId);
            updatePlcUser.setDeptChangeDate(new Date());
            // 记录工作时长
            this.saveWorkingTime(userId, staffInfo);
        }
        plcUserMapper.updateByPrimaryKeySelective(updatePlcUser);
        // 记录用户信息变更log
        this.insertPlcUserChangeLog(plcUser);
    }

    /**
     * 记录工作时长
     *
     * @param userId    用户Id
     * @param staffInfo 员工
     */
    private void saveWorkingTime(Long userId, StaffInfo staffInfo) {
        // 计算工作时长
        int workingTime = DateUtils.daysBetween(staffInfo.getEntryDate(), staffInfo.getLastWorkDate());
        // 离职更新生命周期里的在职时长
        PlcUserField updatePlcUserField = new PlcUserField();
        updatePlcUserField.setFieldValue(String.valueOf(workingTime));
        // 更新在职时长
        Condition<PlcUserField> condition = new Condition<>(PlcUserField.class);
        condition.and().andEqual(PlcUserField::getFieldCode, UserFieldCode.workingTime.name());
        condition.and().andEqual(PlcUserField::getUserId, userId);
        int count = userFieldMapper.updateByHints(updatePlcUserField, condition, new Hints<>().ignoreNullValue(true));
        if (count == 0) {
            // 无数据，则新增
            updatePlcUserField.setUserId(userId);
            updatePlcUserField.setFieldCode(UserFieldCode.workingTime.name());
            updatePlcUserField.setOperatorId(0L);
            updatePlcUserField.setOperatorRealName(Constants.SYSTEM_JOB);
            userFieldMapper.saveByHints(updatePlcUserField, new Hints<>().ignoreNullValue(true));
        }
    }

    /**
     * 记录用户信息变更log
     *
     * @param plcUser 用户
     */
    private void insertPlcUserChangeLog(PlcUser plcUser) {
        Long userId = plcUser.getId();
        // 记录用户信息变更log
        PlcUserChangeLog plcUserChangeLog = userConverter.toPlcUserChangeLog(plcUser);
        // 离职字段，按需记录
        plcUserChangeLog.setPreDeptId(plcUser.getDeptId());
        plcUserChangeLog.setPreDeptChangeDate(plcUser.getDeptChangeDate());
        // 用户属性
        List<PlcUserField> plcUserFieldList = userFieldRepository.findByUserId(userId);
        if (!CollectionUtils.isEmpty(plcUserFieldList)) {
            Map<String, String> collect = plcUserFieldList.stream()
                    .collect(Collectors.toMap(PlcUserField::getFieldCode, f -> Optional.ofNullable(f.getFieldValue()).orElse(""),
                            (key1, key2) -> key2));
            plcUserChangeLog.setDataInfo(JSONObject.toJSONString(collect));
        }
        plcUserChangeLogMapper.insertSelective(plcUserChangeLog);
    }

}

