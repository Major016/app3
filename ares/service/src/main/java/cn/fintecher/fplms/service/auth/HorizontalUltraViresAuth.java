package cn.fintecher.fplms.service.auth;

import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.fintecher.fplms.common.constant.ErrorResponseConstant;
import cn.fintecher.fplms.common.enums.DepartmentType;
import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.service.config.Configs;
import cn.fintecher.fplms.service.service.enums.RemarkTypeEnum;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * HorizontalUltraViresAuth
 *
 * @Auther: Xavier
 * @Description: 根据权限范围检查水平越权公共方法
 * @Date:
 */
@Slf4j
@Component
public class HorizontalUltraViresAuth {

    @Autowired
    private ViresAuthComponent viresAuthComponent;
    @Autowired
    private CaseAuthComponent caseAuthComponent;

    private static final int ADMIN_CHAR = 1;
    private static final int HORIZONTAL_AUTH_OPEN_CHAR = 1;

    @Autowired
    private Configs configs;

    /**
     * 查询电催-个人案件池权限
     *
     * @param userModel
     * @param userAuth
     * @param caseNumber
     */
    private void queryTelPersonAuth(UserModel userModel, UserAuth userAuth, String caseNumber) {
        if (userAuth.isTelPersonQuery()) {
            // 电催经办,个人案件池
            // 团队案件池权限
            try {
                boolean flag = viresAuthComponent.findTelPersonUserAuth(caseNumber, userModel.getUserId());
                if (flag) {
                    return;
                }
            } catch (Exception e) {
                log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
            }

            // 发生越权行为，记录稽核日志
            viresAuthComponent.saveSystemLog(userModel, caseNumber, RemarkTypeEnum.AUTH_VIRES.getDesc(), RemarkTypeEnum.AUTH_VIRES.getDesc());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }

        // 发生越权行为，记录稽核日志
        viresAuthComponent.saveSystemLog(userModel, caseNumber, "未配置菜单权限进行查询", "未配置个人案件池菜单进行查询");
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置菜单权限");
    }

    /**
     * 查询调解-个人案件池权限
     *
     * @param userModel  userModel
     * @param userAuth   userAuth
     * @param caseNumber caseNumber
     */
    private void queryMedPersonAuth(UserModel userModel, UserAuth userAuth, String caseNumber) {
        if (userAuth.isMedPersonQuery()) {
            // 调解：个人案件池、团队案件池权限
            try {
                boolean flag = viresAuthComponent.findUserAuth(caseNumber, userModel.getUserId());
                if (flag) {
                    return;
                }
            } catch (Exception e) {
                log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
            }

            // 发生越权行为，记录稽核日志
            viresAuthComponent.saveSystemLog(userModel, caseNumber, RemarkTypeEnum.AUTH_VIRES.getDesc(), RemarkTypeEnum.AUTH_VIRES.getDesc());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }

        // 发生越权行为，记录稽核日志
        viresAuthComponent.saveSystemLog(userModel, caseNumber, "未配置菜单权限进行查询", "未配置个人案件池菜单进行查询");
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置菜单权限");
    }

    /**
     * 查询委外-个人案件池权限
     *
     * @param userModel
     * @param userAuth
     * @param caseNumber
     */
    private void queryOutPersonAuth(UserModel userModel, UserAuth userAuth, String caseNumber) {
        if (userAuth.isOutPersonQuery()) {
            try {
                boolean flag = viresAuthComponent.findOutPersonalUserAuth(caseNumber, userModel.getUserId());
                if (flag) {
                    return;
                }
            } catch (Exception e) {
                log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
            }

            // 发生越权行为，记录稽核日志
            viresAuthComponent.saveSystemLog(userModel, caseNumber, RemarkTypeEnum.AUTH_VIRES.getDesc(), RemarkTypeEnum.AUTH_VIRES.getDesc());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }

        // 发生越权行为，记录稽核日志
        viresAuthComponent.saveSystemLog(userModel, caseNumber, "未配置菜单权限进行查询", "未配置个人案件池菜单进行查询");
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置菜单权限");
    }

    /**
     * 查询电催-团队案件池权限
     *
     * @param userModel
     * @param userAuth
     * @param caseNumber
     */
    private void queryTelTeamAuth(UserModel userModel, UserAuth userAuth, String caseNumber) {
        if (userAuth.isTelTeamQuery()) {
            // 团队案件池权限
            try {
                boolean flag = viresAuthComponent.findTeamUserAuth(caseNumber, userModel.getDeptId());
                if (flag) {
                    return;
                }
            } catch (Exception e) {
                log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
            }

            // 发生越权行为，记录稽核日志
            viresAuthComponent.saveSystemLog(userModel, caseNumber, RemarkTypeEnum.AUTH_VIRES.getDesc(), RemarkTypeEnum.AUTH_VIRES.getDesc());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }

        // 发生越权行为，记录稽核日志
        viresAuthComponent.saveSystemLog(userModel, caseNumber, "未配置菜单权限进行查询", "未配置电催-团队案件池菜单进行查询");
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置菜单权限");
    }

    /**
     * 查询电催-团队案件池权限
     *
     * @param userModel  userModel
     * @param userAuth   userAuth
     * @param caseNumber caseNumber
     */
    private void queryMedTeamAuth(UserModel userModel, UserAuth userAuth, String caseNumber) {
        if (userAuth.isMedTeamQuery()) {
            // 团队案件池权限
            try {
                boolean flag = viresAuthComponent.findTeamUserAuth(caseNumber, userModel.getDeptId());
                if (flag) {
                    return;
                }
            } catch (Exception e) {
                log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
            }

            // 发生越权行为，记录稽核日志
            viresAuthComponent.saveSystemLog(userModel, caseNumber, RemarkTypeEnum.AUTH_VIRES.getDesc(), RemarkTypeEnum.AUTH_VIRES.getDesc());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }

        // 发生越权行为，记录稽核日志
        viresAuthComponent.saveSystemLog(userModel, caseNumber, "未配置菜单权限进行查询", "未配置电催-团队案件池菜单进行查询");
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "未配置菜单权限");
    }

    /**
     * 查询委外-团队案件池权限
     *
     * @param userModel
     * @param userAuth
     * @param caseNumber
     */
    private void queryOutTeamAuth(UserModel userModel, UserAuth userAuth, String caseNumber) {
        if (userAuth.isOutTeamQuery()) {
            // 委外团队案件池权限
            try {
                boolean flag = viresAuthComponent.findOutTeamUserAuth(caseNumber, userModel.getDeptId());
                if (flag) {
                    return;
                }
            } catch (Exception e) {
                log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
            }

            // 发生越权行为，记录稽核日志
            viresAuthComponent.saveSystemLog(userModel, caseNumber, RemarkTypeEnum.AUTH_VIRES.getDesc(), RemarkTypeEnum.AUTH_VIRES.getDesc());
            throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
        }
    }


    /**
     * 案件操作-催记等
     * 范围：个人案件池，团队案件池
     *
     * @param userModel  当前登录用户信息
     * @param caseNumber 案件号
     */
    public void caseAction(UserModel userModel, String caseNumber) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        queryTenantCodeAuth(userModel, caseNumber);

        if (isSuperAdmin(userModel)) {
            // 超级管理员关闭认证
            log.debug("水平越权校验-超级管理员未认证:{}", userModel.getUserName());
            return;
        }

        UserAuth userAuth = viresAuthComponent.findUserAuth(userModel);
        if (userAuth.isInBoundQuery()) {
            // inbound人员可以操作全部案件池
            return;
        }
        if (userAuth.isSynthesizeQuery()) {
            // 配置了综合查询权限可以操作全部案件
            return;
        }
        if (1==1) {
            if (userAuth.isTelTeamQuery()) {
                log.debug("水平越权校验-电催-团队案件池操作-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                if (isAdmin(userModel)) {
                    // 部门管理员可以看当前部门及以下案件
                    queryTelTeamAuth(userModel, userAuth, caseNumber);
                    return;
                }
                queryTelPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
            if (userAuth.isTelPersonQuery()) {
                log.debug("水平越权校验-电催-个人案件池操作-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                queryTelPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
        }
        if (isOutUser(userModel)) {
            if (userAuth.isOutTeamQuery()) {
                log.debug("水平越权校验-委外-团队案件池操作-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                if (isAdmin(userModel)) {
                    // 部门管理员可以看当前部门及以下案件
                    queryOutTeamAuth(userModel, userAuth, caseNumber);
                    return;
                }
                queryOutPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
            if (userAuth.isOutPersonQuery()) {
                log.debug("水平越权校验-委外-个人案件池操作-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                queryOutPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
        }

        if (isUniversalUser(userModel)) {
            log.debug("水平越权未校验，用户类型为综合组，用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
            return;
        }
        // 是否是调解
        if (this.isMedUser(userModel)) {
            // 调解全部
            if (userAuth.isMedAllQuery()) {
                log.debug("水平越权校验-案件详情查询-调解-全部案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                return;
            }
            // 调解团队
            if (userAuth.isMedTeamQuery()) {
                log.debug("水平越权校验-案件详情查询-调解-团队案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                if (isAdmin(userModel)) {
                    // 部门管理员可以看当前部门及以下案件
                    this.queryMedTeamAuth(userModel, userAuth, caseNumber);
                    return;
                }
                this.queryMedPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
            // 调解个人
            if (userAuth.isMedPersonQuery()) {
                log.debug("水平越权校验-案件详情查询-调解-个人案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                // 个人案件池权限
                this.queryMedPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
        }
        // 发生越权行为，记录稽核日志
        log.debug("水平越权-出现找不到未定义的用户信息,用户id:{},用户姓名:{},案件号:{}", userModel.getUserId(), userModel.getUserName(), caseNumber);
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
    }

    /**
     * 租户Code鉴权
     *
     * @param userModel  当前用户
     * @param caseNumber 客户号
     */
    private void queryTenantCodeAuth(UserModel userModel, String caseNumber) {
        try {
            boolean flag = viresAuthComponent.findTenantCodeAuth(caseNumber, userModel);
            if (flag) {
                return;
            }
        } catch (Exception e) {
            log.error("水平越权-权限验证出现异常：{}", e.getMessage(), e);
        }
        // 发生越权行为，记录稽核日志
        viresAuthComponent.saveSystemLog(userModel, caseNumber, "水平越权", "水平越权");
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
    }

    /**
     * 案件详情页通用接口查询
     * 范围：个人案件池，团队案件池，全部案件池，InBound查询，综合查询
     *
     * @param userModel  the user model
     * @param caseNumber the case number
     */
    public void caseDetailQuery(UserModel userModel, String caseNumber) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        queryTenantCodeAuth(userModel, caseNumber);

        if (isSuperAdmin(userModel)) {
            // 超级管理员关闭认证
            log.debug("水平越权校验-超级管理员未认证:{}", userModel.getUserName());
            return;
        }

        UserAuth userAuth = viresAuthComponent.findUserAuth(userModel);
        if (userAuth.isSynthesizeQuery()) {
            // 综合查询权限可以查看全部案件
            log.debug("水平越权校验-案件详情查询-综合查询-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
            return;
        }
        if (userAuth.isInBoundQuery()) {
            // inBound查询权限可以查看全部案件
            log.debug("水平越权校验-案件详情查询-inBound-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
            return;
        }
        if (1==1) {
            if (userAuth.isTelAllQuery()) {
                // 电催全部案件池查询权限可以查看全部案件
                log.debug("水平越权校验-案件详情查询-电催-全部案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                return;
            }
            if (userAuth.isTelTeamQuery()) {
                log.debug("水平越权校验-案件详情查询-电催-团队案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                if (isAdmin(userModel)) {
                    // 部门管理员可以看当前部门及以下案件
                    queryTelTeamAuth(userModel, userAuth, caseNumber);
                    return;
                }
                queryTelPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
            if (userAuth.isTelPersonQuery()) {
                log.debug("水平越权校验-案件详情查询-电催-个人案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                // 个人案件池权限
                queryTelPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
        }
        if (isOutUser(userModel)) {
            if (userAuth.isOutTeamQuery()) {
                log.debug("水平越权校验-案件详情查询-委外-团队案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                // 委外团队案件池权限
                if (isAdmin(userModel)) {
                    queryOutTeamAuth(userModel, userAuth, caseNumber);
                    return;
                }
                queryOutPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
            if (userAuth.isOutPersonQuery()) {
                log.debug("水平越权校验-案件详情查询-委外-个人案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                queryOutPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
        }

        if (isUniversalUser(userModel)) {
            log.debug("水平越权未校验，用户类型为综合组，用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
            return;
        }
        // 是否是调解
        if (this.isMedUser(userModel)) {
            // 调解全部
            if (userAuth.isMedAllQuery()) {
                log.debug("水平越权校验-案件详情查询-调解-全部案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                return;
            }
            // 调解团队
            if (userAuth.isMedTeamQuery()) {
                log.debug("水平越权校验-案件详情查询-调解-团队案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                if (isAdmin(userModel)) {
                    // 部门管理员可以看当前部门及以下案件
                    this.queryMedTeamAuth(userModel, userAuth, caseNumber);
                    return;
                }
                this.queryMedPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
            // 调解个人
            if (userAuth.isMedPersonQuery()) {
                log.debug("水平越权校验-案件详情查询-调解-个人案件池-用户:{}, 用户id:{} 案件号:{}", userModel.getUserName(), userModel.getUserId(), caseNumber);
                // 个人案件池权限
                this.queryMedPersonAuth(userModel, userAuth, caseNumber);
                return;
            }
        }
        log.debug("水平越权-出现找不到未定义的用户信息,用户id:{},用户姓名:{},案件号:{}", userModel.getUserId(), userModel.getUserName(), caseNumber);
        throw new CjjClientException(ErrorResponseConstant.COMMON_CODE, "没有权限操作该客户！");
    }

    /**
     * Case detail query.
     *
     * @param userModel  the user model
     * @param collection the collection
     */
    public void caseDetailQuery(UserModel userModel, Collection<String> collection) {
        for (String cs : collection) {
            caseDetailQuery(userModel, cs);
        }
    }

    /**
     * Update auth.
     *
     * @param last the last
     * @param now  the now
     */
    public void updateAuth(CaseInfoRecord last, CaseInfoRecord now) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        if (null != last) {
            // 删除以前分配的redis
            caseAuthComponent.delCaseAuth(last.getCaseInfo().getCaseNumber());
        }

        // 重新生成redis授权信息
        caseAuthComponent.initRecordAuthDetail(now);
    }

    private boolean queryAuthIsOpen() {
        Integer horizontalAuthSwitch = configs.getHorizontalAuthSwitch();
        if (null == horizontalAuthSwitch || horizontalAuthSwitch == 0) {
            log.debug("水平越权校验-未开启:{}", horizontalAuthSwitch);
            return true;
        }
        if (horizontalAuthSwitch != HORIZONTAL_AUTH_OPEN_CHAR) {
            log.debug("水平越权校验-开关不等于1:{}", horizontalAuthSwitch);
            return true;
        }

        return false;
    }

    /**
     * Update case auth.
     *
     * @param caseNumber the case number
     */
    public void updateCaseAuth(String caseNumber) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        caseAuthComponent.delCaseAuth(caseNumber);
    }

    /**
     * Create case auth.
     *
     * @param caseNumber the case number
     */
    public void createCaseAuth(String caseNumber) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        caseAuthComponent.createAuthDetail(caseNumber);
    }

    /**
     * Create auth.
     */
    public void createAuth() {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        viresAuthComponent.createDeptAuth();
    }

    private boolean isOutUser(UserModel userModel) {
        // 用户部门的信息为委外
        return DepartmentType.OUTER.equals(userModel.getDepartmentType());
    }

    private boolean isUniversalUser(UserModel userModel) {
        // 用户部门的信息为综合组（超级管理员）
        return DepartmentType.UNIVERSAL.equals(userModel.getDepartmentType());
    }

    /**
     * 是否是调解人员
     *
     * @param userModel userModel
     * @return boolean false 是 true 否
     */
    private boolean isMedUser(UserModel userModel) {
        // 用户部门的信息为调解
        return DepartmentType.MEDIATION.equals(userModel.getDepartmentType());
    }

    /**
     * 是否是管理员
     *
     * @param userModel the user model
     * @return boolean
     */
    public static Boolean isAdmin(UserModel userModel) {
        return Objects.nonNull(userModel.getIsAdmin()) && userModel.getIsAdmin().equals(ADMIN_CHAR);
    }

    /**
     * 是否是超级管理员
     *
     * @param userModel the user model
     * @return boolean
     */
    public static Boolean isSuperAdmin(UserModel userModel) {
        AtomicBoolean flag = new AtomicBoolean(false);
        if (!userModel.getRoleIds().isEmpty()) {
            // 检查当前用户角色中是否包含超级管理员
            userModel.getRoleIds().forEach(role -> {
                if (role == 1) {
                    flag.set(true);
                }
            });
        }

        return flag.get();
    }

    /**
     * Update case list auth.
     *
     * @param collection the collection
     */
    public void updateCaseListAuth(Collection<String> collection) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        if (CollectionUtils.isEmpty(collection)) {
            return;
        }

        for (String cs : collection) {
            updateCaseAuth(cs);
        }
    }

    /**
     * Create case list auth.
     *
     * @param collection the collection
     */
    public void createCaseListAuth(Collection<String> collection) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        if (CollectionUtils.isEmpty(collection)) {
            return;
        }

        for (String cs : collection) {
            createCaseAuth(cs);
        }
    }

    /**
     * Update user auth.
     *
     * @param userId the user id
     * @param roles  the roles
     */
    public void updateUserAuth(Long userId, Set<Role> roles) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        viresAuthComponent.updateUserAuth(userId, roles);
    }

    /**
     * Update user auth.
     *
     * @param userIdList the user id list
     */
    public void updateUserAuth(List<Long> userIdList) {
        // 0.查询开关是否开启,1开启其他为关闭
        if (queryAuthIsOpen()) return;

        viresAuthComponent.updateUserAuth(userIdList);
    }

    /**
     * 刷新案件权限
     *
     * @param caseNumberList 案件号
     */
    public void refreshCaseAuth(List<String> caseNumberList) {
        if (CollectionUtils.isEmpty(caseNumberList)) {
            return;
        }
        // 删除老案件权限
        this.updateCaseListAuth(caseNumberList);
        // 重新生成案件权限
        this.createCaseListAuth(caseNumberList);
    }
}
