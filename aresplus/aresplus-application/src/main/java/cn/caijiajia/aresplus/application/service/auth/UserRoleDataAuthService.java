package cn.caijiajia.aresplus.application.service.auth;

import cn.caijiajia.aresplus.dto.enums.DataAuthType;
import cn.caijiajia.aresplus.dto.model.UserModel;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcUserMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.List;

/**
 * 数据权限
 *
 * @author shijianpeng
 */
@Service
public class UserRoleDataAuthService {
    @Resource
    private PlcUserMapper plcUserMapper;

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

    /**
     * 获取数据权限下的用户
     *
     * @param userModel userModel
     * @return List<Long>
     */
    public List<Long> getLimitUserIdByDataAuth(UserModel userModel) {
        String dataAuth = userModel.getDataAuth();
        if (StringUtils.isBlank(dataAuth)) {
            return null;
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
     * 获取数据权限下的姓名
     *
     * @param userModel userModel
     * @return List<Long>
     */
    public List<String> getLimitRealNameByDataAuth(UserModel userModel) {
        List<Long> userIdList = this.getLimitUserIdByDataAuth(userModel);
        if (CollectionUtils.isEmpty(userIdList)) {
            return null;
        }
        return plcUserMapper.queryRealNameByUserIdAndIsNotDel(userIdList);
    }

    /**
     * 当前登陆用户，是否具有targetUserId的数据权限
     *
     * @param userModel    当前登陆用户
     * @param targetUserId 目标UserId
     * @return boolean true 是 false 否
     */
    public boolean isAuth(UserModel userModel, Long targetUserId) {
        Long userId = userModel.getUserId();
        // 是否本人
        if (userId.equals(targetUserId)) {
            return true;
        }
        // 是否数据权限可见案件
        List<Long> deptAllUserId = userModel.getDeptAllUserId();
        return CollectionUtils.isNotEmpty(deptAllUserId) && deptAllUserId.contains(targetUserId);
    }

}
