package cn.fintecher.fplms.service.service;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.CommonFlag;
import cn.fintecher.fplms.common.enums.DataAuthType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.service.repository.DepartmentRepository;
import cn.fintecher.fplms.service.repository.PlcRoleDataAuthRepository;
import cn.fintecher.fplms.service.repository.UserRepository;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 数据权限
 *
 * @author shijianpeng
 */
@Service
public class UserRoleDataAuthService {
    @Resource
    private DepartmentService departmentService;
    @Resource
    private PlcRoleDataAuthRepository plcRoleDataAuthRepository;
    @Resource
    private DepartmentRepository departmentRepository;
    @Resource
    private UserRepository userRepository;

    /**
     * 获取数据权限
     *
     * @param roleIdList 角色IdList
     * @return String
     */
    public String getDataAuth(Set<Long> roleIdList) {
        List<String> dataAuthList = plcRoleDataAuthRepository.queryDataAuthByRoleId(roleIdList);
        if (dataAuthList.contains(DataAuthType.ALL.name())) {
            return DataAuthType.ALL.name();
        }
        if (dataAuthList.contains(DataAuthType.DEPARTMENT.name())) {
            return DataAuthType.DEPARTMENT.name();
        }
        if (dataAuthList.contains(DataAuthType.SELF.name())) {
            return DataAuthType.SELF.name();
        }
        return "";
    }

    /**
     * 获取数据权限下的用户
     *
     * @param userModel userModel
     * @return List<Long>
     */
    public List<Long> getLimitUserIdByDataAuth(UserModel userModel) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            // old version
            return userModel.getDeptAllUserId();
        }
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return null;
        }
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            return userModel.getDeptAllUserId();
        }
        return Collections.singletonList(userModel.getUserId());
    }

    /**
     * 获取数据权限下的用户
     *
     * @param userModel userModel
     * @return List<Long>
     */
    public List<Long> getUserIdByDataAuth(UserModel userModel) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            // old version
            return userModel.getDeptAllUserId();
        }
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return null;
        }
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            List<Long> deptAllUserId = userModel.getDeptAllUserId();
            if (CollectionUtils.isEmpty(deptAllUserId)) {
                throw new CjjClientException(ErrorResponseConstant.DATA_AUTH_ERROR_CODE, ErrorResponseConstant.DATA_AUTH_ERROR_MSG);
            }
            return deptAllUserId;
        }
        return Collections.singletonList(userModel.getUserId());
    }

    /**
     * 获取数据权限下的用户-Db
     *
     * @param userModel userModel
     * @return List<Long>
     */
    public List<Long> getLimitUserIdByDataAuthFromDb(UserModel userModel) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            // old version
            Set<Long> ownerDeptSet = this.getCurrentAndSubDepartmentId(userModel);
            return CollectionUtils.isEmpty(ownerDeptSet) ? Collections.singletonList(userModel.getUserId()) : userRepository.findAllUsers(ownerDeptSet);
        }
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return null;
        }
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            Set<Long> ownerDeptSet = this.getCurrentAndSubDepartmentId(userModel);
            return CollectionUtils.isEmpty(ownerDeptSet) ? Collections.singletonList(userModel.getUserId()) : userRepository.findAllUsers(ownerDeptSet);
        }
        return Collections.singletonList(userModel.getUserId());
    }

    /**
     * 获取数据权限下的用户-Db
     *
     * @param userModel    userModel
     * @param ownerDeptSet ownerDeptSet
     * @return List<Long>
     */
    public List<Long> getLimitUserIdByDataAuthFromDb(UserModel userModel, Set<Long> ownerDeptSet) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            // old version
            return CollectionUtils.isEmpty(ownerDeptSet) ? Collections.singletonList(userModel.getUserId()) : userRepository.findAllUsers(ownerDeptSet);
        }
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return null;
        }
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            return CollectionUtils.isEmpty(ownerDeptSet) ? Collections.singletonList(userModel.getUserId()) : userRepository.findAllUsers(ownerDeptSet);
        }
        return Collections.singletonList(userModel.getUserId());
    }

    /**
     * 获取数据权限下的机构Id
     *
     * @param userModel userModel
     * @return List<Long>
     */
    public List<Long> getLimitDeptIdByDataAuth(UserModel userModel) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            // old version
            return userModel.getDeptIds();
        }
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return null;
        }
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            return userModel.getDataAuthDeptIds();
        }
        return Collections.singletonList(userModel.getDeptId());
    }

    /**
     * 获取数据权限下的机构Id-Db
     *
     * @param userModel userModel
     * @return Set<Long>
     */
    public Set<Long> getLimitDeptIdByDataAuthFromDb(UserModel userModel) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            // old version
            return this.getCurrentAndSubDepartmentId(userModel);
        }
        if (DataAuthType.ALL.name().equals(dataAuth)) {
            return null;
        }
        if (DataAuthType.DEPARTMENT.name().equals(dataAuth)) {
            return this.getCurrentAndSubDepartmentId(userModel);
        }
        return Collections.singleton(userModel.getDeptId());
    }

    /**
     * 获取机构及子机构：展示该用户所在机构及子机构的数据。
     *
     * @param userModel userModel
     * @return Set<Long>
     */
    public Set<Long> getCurrentAndSubDepartmentId(UserModel userModel, List<Long> deptIds) {
        Set<Long> ownerDeptIdSet = new HashSet<>();
        List<Long> ownerDeptIdList = departmentRepository.queryIdByUserName(userModel.getUserName());
        if (CollectionUtils.isNotEmpty(ownerDeptIdList)) {
            ownerDeptIdList.forEach(deptId -> ownerDeptIdSet.addAll(departmentService.getParentIdBySubDepartmentsId(deptId)));
        }
        if (CommonFlag.YES.getCode().equals(userModel.getIsAdmin())) {
            ownerDeptIdSet.addAll(deptIds);
        }
        return ownerDeptIdSet;
    }

    /**
     * 获取机构及子机构：展示该用户所在机构及子机构的数据。
     *
     * @param userModel userModel
     * @return Set<Long>
     */
    public Set<Long> getCurrentAndSubDepartmentId(UserModel userModel) {
        Set<Long> ownerDeptIdSet = new HashSet<>();
        List<Long> ownerDeptIdList = departmentRepository.queryIdByUserName(userModel.getUserName());
        if (CollectionUtils.isNotEmpty(ownerDeptIdList)) {
            ownerDeptIdList.forEach(deptId -> ownerDeptIdSet.addAll(departmentService.getParentIdBySubDepartmentsId(deptId)));
        }
        if (CommonFlag.YES.getCode().equals(userModel.getIsAdmin())) {
            List<Long> deptIds = departmentService.getParentIdBySubDepartmentsId(userModel.getDeptId());
            ownerDeptIdSet.addAll(deptIds);
        }
        return ownerDeptIdSet;
    }

    /**
     * 是否是全部
     *
     * @param userModel 用户
     * @return boolean true 是 false 否
     */
    public boolean isDataAuthAll(UserModel userModel) {
        return DataAuthType.ALL.name().equals(userModel.getDataAuth());
    }

    /**
     * 是否是当前机构及子机构
     *
     * @param userModel 用户
     * @return boolean true 是 false 否
     */
    public boolean isDataAuthDepartment(UserModel userModel) {
        return DataAuthType.DEPARTMENT.name().equals(userModel.getDataAuth());
    }

    /**
     * 是否是本人
     *
     * @param userModel 用户
     * @return boolean true 是 false 否
     */
    public boolean isDataAuthSelf(UserModel userModel) {
        return DataAuthType.SELF.name().equals(userModel.getDataAuth());
    }

}
