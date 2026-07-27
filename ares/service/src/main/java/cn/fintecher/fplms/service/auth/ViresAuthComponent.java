package cn.fintecher.fplms.service.auth;

import cn.fintecher.fplms.common.model.UserModel;
import cn.fintecher.fplms.entity.domain.CaseInfoRecord;
import cn.fintecher.fplms.entity.managentment.Department;
import cn.fintecher.fplms.entity.managentment.Role;
import cn.fintecher.fplms.entity.managentment.SystemLoginLog;
import cn.fintecher.fplms.service.repository.SystemLoginLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Date;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * The type Vires auth component.
 */
@Slf4j
@Component
public class ViresAuthComponent {

    @Autowired
    private SystemLoginLogRepository systemLoginLogRepository;
    @Autowired
    private UserAuthComponent userAuthComponent;
    @Autowired
    private CaseAuthComponent caseAuthComponent;
    @Autowired
    private DeptAuthComponent deptAuthComponent;

    /**
     * 保存稽核日志
     *
     * @param userModel  the user model
     * @param caseNumber the case number
     * @param Remark     the remark
     * @param message    the message
     */
    public void saveSystemLog(UserModel userModel, String caseNumber, String Remark, String message) {
        SystemLoginLog systemLogs = new SystemLoginLog();
        systemLogs.setOperator(userModel.getUserName());
        systemLogs.setOperateTime(new Date());
        systemLogs.setCaseNumber(caseNumber);
        systemLogs.setRemark(Remark);
        systemLogs.setClientIp("");
        systemLogs.setFailureReason("发生" + message + "，用户名:" + userModel.getUserName() + ",id:" + userModel.getUserId() + ",客户号：" + caseNumber);
        systemLogs.setLoginStatus("0");
        systemLogs.setCreatedAt(new Date());
        systemLogs.setUpdatedAt(new Date());
        systemLoginLogRepository.save(systemLogs);
    }


    /**
     * 初始化全部部门的授权信息
     */
    public void createDeptAuth() {
        log.info("初始化全部部门的授权信息");
        deptAuthComponent.initAllDeptAuth();
    }

    /**
     * Find user auth user auth.
     *
     * @param userModel the user model
     * @return the user auth
     */
    public UserAuth findUserAuth(UserModel userModel) {
        return userAuthComponent.findUserAuth(userModel);
    }

    /**
     * Update user auth.
     *
     * @param userId the user id
     * @param roles  the roles
     */
    public void updateUserAuth(Long userId, Set<Role> roles) {
        userAuthComponent.saveUserAuthToRedis(userId, roles);
    }

    /**
     * Update user auth.
     *
     * @param userIdList the user id list
     */
    public void updateUserAuth(List<Long> userIdList) {
        userIdList.forEach(userId -> userAuthComponent.delUserResource(userId));
    }

    /**
     * 电催个人案件用户权限认定
     *
     * @param caseNumber 案件号
     * @param userId     用户id
     * @return ture -是当前用户案件 false-非当前用户案件
     */
    public boolean findTelPersonUserAuth(String caseNumber, Long userId) {
        return findUserAuth(caseNumber, userId);
    }

    /**
     * 委外个人案件用户权限认定
     *
     * @param caseNumber 案件号
     * @param userId     用户id
     * @return ture -是当前用户案件 false-非当前用户案件
     */
    public boolean findOutPersonalUserAuth(String caseNumber, Long userId) {
        return findUserAuth(caseNumber, userId);
    }

    /**
     * Find user auth boolean.
     *
     * @param caseNumber the case number
     * @param userId     the user id
     * @return the boolean
     */
    public boolean findUserAuth(String caseNumber, Long userId) {
        String userIdStr = userId.toString();
        boolean flag = caseAuthComponent.findPersonKey(caseNumber, userIdStr);
        if (flag) {
            return true;
        }

        // 使用数据库中数据进行鉴权
        CaseInfoRecord record = caseAuthComponent.findPersonKeyByDb(caseNumber);
        if (null == record) {
            // 案件不存在
            return false;
        }

        if (null != record.getCurrentCollectorId()) {
            flag = Objects.equals(record.getCurrentCollectorId(), userId);
            if (flag) {
                // 重新生成redis中数据
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }
        if (null != record.getAssistCollectorId()) {
            flag = Objects.equals(record.getAssistCollectorId(), userId);
            if (flag) {
                // 重新生成redis中数据
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }

        return false;
    }

    /**
     * 团队案件池权限认定
     *
     * @param caseNumber the case number
     * @param deptId     the dept id
     * @return boolean
     */
    public boolean findTeamUserAuth(String caseNumber, Long deptId) {
        String deptMsg = deptAuthComponent.findDeptMsgById(deptId);
        boolean flag = caseAuthComponent.findTeamKey(caseNumber, deptMsg);
        if (flag) {
            return true;
        }

        // 使用数据库中数据进行鉴权
        CaseInfoRecord record = caseAuthComponent.findPersonKeyByDb(caseNumber);
        if (null == record) {
            // 案件不存在
            return false;
        }

        if (null != record.getCurrentCollectorId()) {
            Department majorDept = userAuthComponent.findUserDept(record.getCurrentCollectorId());
            String majorCaseDeptStr = deptAuthComponent.findDeptMsgByDb(majorDept);
            if (caseAuthComponent.deptContains(deptMsg, majorCaseDeptStr)) {
                // 重新生成redis中数据
                deptAuthComponent.delDeptRedis(majorDept.getId());
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }

        if (null != record.getAssistCollectorId()) {
            // 查询当前案件协催部门的父子结构
            Department assistDept = userAuthComponent.findUserDept(record.getAssistCollectorId());
            String assistCaseDeptStr = deptAuthComponent.findDeptMsgByDb(assistDept);
            if (caseAuthComponent.deptContains(deptMsg, assistCaseDeptStr)) {
                // 重新生成redis中数据
                deptAuthComponent.delDeptRedis(assistDept.getId());
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }

        return false;
    }

    /**
     * 租户Code鉴权
     *
     * @param caseNumber 客户号
     * @param userModel  当前用户
     * @return boolean true 通过 false 不通过
     */
    public boolean findTenantCodeAuth(String caseNumber, UserModel userModel) {
        String selectTenantCode = userModel.getSelectTenantCode();
        if (StringUtils.isBlank(selectTenantCode)) {
            log.info("selectTenantCode is blank,userId:{}", userModel.getUserId());
            return true;
        }
        return caseAuthComponent.isTenantCodeMatch(caseNumber, selectTenantCode);
    }

    /**
     * Init case auth in redis.
     *
     * @param caseNumber the case number
     * @param record     the record
     */
    public void initCaseAuthInRedis(String caseNumber, CaseInfoRecord record) {
        caseAuthComponent.delCaseAuth(caseNumber);
        caseAuthComponent.initRecordAuthDetail(record);
    }


    /**
     * Find out team user auth boolean.
     *
     * @param caseNumber the case number
     * @param deptId     the dept id
     * @return the boolean
     */
    public boolean findOutTeamUserAuth(String caseNumber, Long deptId) {
        String deptMsg = deptAuthComponent.findDeptMsgById(deptId);
        boolean flag = caseAuthComponent.findTeamKey(caseNumber, deptMsg);
        if (flag) {
            return true;
        }

        // 使用数据库中数据进行鉴权
        CaseInfoRecord record = caseAuthComponent.findPersonKeyByDb(caseNumber);
        if (null == record) {
            // 案件不存在
            return false;
        }

        if (null != record.getCurrentCollectorId()) {
            Department majorDept = userAuthComponent.findUserDept(record.getCurrentCollectorId());
            String majorCaseDeptStr = deptAuthComponent.findDeptMsgByDb(majorDept);
            if (caseAuthComponent.deptContains(deptMsg, majorCaseDeptStr)) {
                // 重新生成redis中数据
                deptAuthComponent.delDeptRedis(majorDept.getId());
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }

        if (null != record.getAssistCollectorId()) {
            // 查询当前案件协催部门的父子结构
            Department assistDept = userAuthComponent.findUserDept(record.getCurrentCollectorId());
            String assistCaseDeptStr = deptAuthComponent.findDeptMsgByDb(assistDept);
            if (caseAuthComponent.deptContains(deptMsg, assistCaseDeptStr)) {
                // 重新生成redis中数据
                deptAuthComponent.delDeptRedis(assistDept.getId());
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }

        if (null != record.getDeptId()) {
            // 案件属于待分配
            String userDeptMsg = deptAuthComponent.findDeptMsgByIdInDb(deptId);
            // 当前案件所属部门层级
            String caseDeptMsg = deptAuthComponent.findDeptMsgByIdInDb(record.getDeptId());

            if (caseAuthComponent.deptContains(userDeptMsg, caseDeptMsg)) {
                // 重新生成redis中数据
                initCaseAuthInRedis(caseNumber, record);
                return true;
            }
        }

        return false;
    }

}
