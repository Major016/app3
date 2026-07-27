package cn.caijiajia.aresplus.application.repository.user;

import cn.caijiajia.aresplus.dto.common.ErrorResponseConstant;
import cn.caijiajia.aresplus.dto.enums.CaseSwitchTypeEnum;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCollectionFileInfoMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcDepartmentMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcHandleMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCollectionFileInfo;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcHandle;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcUser;
import cn.caijiajia.collectionbase.model.BaseUserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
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
    private PlcHandleMapper plcHandleMapper;
    @Resource
    private PlcDepartmentMapper plcDepartmentMapper;
    @Resource
    private PlcCollectionFileInfoMapper plcCollectionFileInfoMapper;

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

    public List<PlcUser> checkIfUserLegal(Set<String> users){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getUserName, users);
        graphCondition.and().andEqual(PlcUser::getIsDel, 1);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    public List<PlcUser> findByUserNameSet(Set<String> userNames){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getUserName, userNames);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    public List<PlcUser> findByRealName(String realName) {
        Condition<PlcUser> userCondition = new Condition<>(PlcUser.class);
        userCondition.and().andEqual(PlcUser::getRealName, realName);
        return plcUserMapper.findAllByCondition(userCondition);
    }

    public List<PlcUser> findByUserNames(List<String> userNames){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getUserName, userNames);
        return plcUserMapper.findAllByCondition(graphCondition);
    }

    public PlcUser findById(Long id) {
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andEqual(PlcUser::getId, id);
        return plcUserMapper.findOne(graphCondition);
    }

    public  String findModelByUserId(Long userId){
        return plcUserMapper.findModelByUserId(userId);
    }

    public List<String> findAllRoleNameByUserId(Long userId){
        return plcUserMapper.findAllRoleNameByUserId(userId);
    }

    public List<Long> findAllRoleIdByUserId(Long userId){
        return plcUserMapper.findAllRoleIdByUserId(userId);
    }

    public List<String> findAllRuleCodeIdByUserId(Long userId){
        return plcUserMapper.findAllRuleCodeIdByUserId(userId);
    }
    public List<PlcUser> findByUserIds(List<Long> userIdList){
        Condition<PlcUser> graphCondition = new Condition<>(PlcUser.class);
        graphCondition.and().andIn(PlcUser::getId, userIdList);
        return  plcUserMapper.findAllByCondition(graphCondition);
    }

    public void save(PlcUser plcUser) {
        plcUserMapper.updateByPrimaryKeyHints(plcUser, new Hints().ignoreNullValue(true));
    }

    public List<Long> selectUserIdByRoleIdList(List<Long> roleIdList) {
        return plcUserMapper.selectUserIdByRoleIdList(roleIdList);
    }

    public List<Long> selectUserIdByRoleIdListAndDeptIdList(List<Long> roleIdList, List<Long> deptIdList) {
        return plcUserMapper.selectUserIdByRoleIdListAndDeptIdList(roleIdList, deptIdList);
    }

    /**
     * 获取内部平台UserUid
     *
     * @param userModel userModel
     * @return String UserUid
     */
    public String getInternalUserUid(UserModel userModel) {
        String userUid;
        // by scene
        switch (userModel.getDepartmentType()) {
            case OUTER:
                userUid = plcUserMapper.getUidByDeptOwnerUserName(userModel.getDeptId());
                break;
            default:
                userUid = userModel.getUid();
        }
        return userUid;
    }

    /**
     * 获取委用户对应的内部平台UserUid
     *
     * @param userId userId
     * @return String
     */
    public String getInternalUserUidWhenOuter(Long userId) {
        PlcUser user = plcUserMapper.findByPrimaryKey(userId);
        PlcUser leaderUser = plcUserMapper.getLeaderByUserId(user.getId());
        if (leaderUser == null) {
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "leader user is null");
        }
        return leaderUser.getUserUid();
    }

    /**
     * 获取内部平台UserName
     *
     * @param userModel userModel
     * @return String 用户名
     */
    public String getInternalUserName(UserModel userModel) {
        String userName;
        // by scene
        switch (userModel.getDepartmentType()) {
            case OUTER:
                userName = plcDepartmentMapper.selectOwnerUserNameById(userModel.getDeptId());
                break;
            default:
                userName = userModel.getUserName();
        }
        return userName;
    }

    /**
     * 获取内部平台UserName
     *
     * @param baseUserModel baseUserModel
     * @return String 用户名
     */
    public String getInternalUserName(BaseUserModel baseUserModel) {
        String userName;
        // by scene
        switch (baseUserModel.getDepartmentType()) {
            case OUTER:
                userName = plcDepartmentMapper.selectOwnerUserNameById(baseUserModel.getDeptId());
                break;
            default:
                userName = baseUserModel.getUserName();
        }
        return userName;
    }

    /**
     * 保存用户证件照关联
     *
     * @param userId                用户Id
     * @param sourceImageFileInfo   文件关联记录
     * @param compressImageFileInfo 文件关联记录
     */
    @Transactional(rollbackFor = Exception.class)
    public void saveUserIdPhotoLink(Long userId, PlcCollectionFileInfo sourceImageFileInfo, PlcCollectionFileInfo compressImageFileInfo) {
        // 废弃老的记录
        this.updateOldUserIdPhotoLink(userId, sourceImageFileInfo.getCategory());
        // 废弃老的记录
        this.updateOldUserIdPhotoLink(userId, compressImageFileInfo.getCategory());
        int row;
        // 保存新的记录
        plcCollectionFileInfoMapper.insertSelective(sourceImageFileInfo);
        plcCollectionFileInfoMapper.insertSelective(compressImageFileInfo);
        // 原图
        Long id = sourceImageFileInfo.getId();
        // 关联用户
        PlcUser plcUser = new PlcUser();
        plcUser.setId(userId);
        plcUser.setIdPhotoId(id);
        row = plcUserMapper.updateByPrimaryKeyHints(plcUser, new Hints<>().ignoreNullValue(true));
        log.info("update user id photo,id:{},row:{}", userId, row);
    }

    /**
     * 更新老的用户证件照关联
     *
     * @param userId
     * @param category
     */
    private void updateOldUserIdPhotoLink(Long userId, String category) {
        // 废弃老的记录
        Condition<PlcCollectionFileInfo> condition = new Condition<>(PlcCollectionFileInfo.class);
        condition.and().andEqual(PlcCollectionFileInfo::getUnionId, userId)
                .andEqual(PlcCollectionFileInfo::getCategory, category)
                .andEqual(PlcCollectionFileInfo::getStatus, Boolean.TRUE);
        // 更新老的记录状态
        PlcCollectionFileInfo updatePlcCollectionFileInfo = new PlcCollectionFileInfo();
        updatePlcCollectionFileInfo.setStatus(Boolean.FALSE);
        int row = plcCollectionFileInfoMapper.updateByHints(updatePlcCollectionFileInfo, condition, new Hints<>().ignoreNullValue(true));
        log.info("update old user id photo,id:{},row:{}", userId, row);
    }

    /**
     * 根据规则Id查询规则关联的权限
     *
     * @param id 规则Id
     * @return List<PlcUser>
     */
    public List<PlcUser> getMedUsersByRuleId(Long id) {
        Condition<PlcHandle> condition = new Condition<>(PlcHandle.class);
        condition.and().andEqual(PlcHandle::getRuleId, id);
        // 查询规则码下的经办资源
        List<PlcHandle> plcHandleList = plcHandleMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(plcHandleList)) {
            return new ArrayList<>();
        }
        List<Long> userIdList = plcHandleList.stream().map(PlcHandle::getUserId).collect(Collectors.toList());
        // 查询调解用户信息
        return plcUserMapper.selectAllMedUserByAllocating(userIdList, CaseSwitchTypeEnum.OPEN.name());
    }

    /**
     * 根据用户名查询真实姓名
     *
     * @param userNameList 用户名
     * @return 真实姓名
     */
    public Map<String, String> getRealNameMapByUserName(List<String> userNameList) {
        if (CollectionUtils.isEmpty(userNameList)) {
            log.warn("getRealNameMapByUserName：userNameList is null");
            return new HashMap<>();
        }
        List<PlcUser> resList = plcUserMapper.getRealNameListByUserName(userNameList);
        if (CollectionUtils.isEmpty(resList)) {
            log.warn("getRealNameMapByUserName：resList is null");
            return new HashMap<>();
        }
        return resList.stream().collect(Collectors.toMap(PlcUser::getUserName, PlcUser::getRealName, (v1, v2) -> v1));
    }

    /**
     * 根据部门ID集合和租户编码查询用户名称集合
     * @param deptIds 部门ID集合
     * @return List<String>
     */
    public List<String> findAllUserNamesByDeptIds(Collection<Long> deptIds) {
        return plcUserMapper.selectUserNamesByDeptIds(deptIds);
    }

}
