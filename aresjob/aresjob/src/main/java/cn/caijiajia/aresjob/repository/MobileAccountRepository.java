package cn.caijiajia.aresjob.repository;

import cn.caijiajia.aresjob.enums.personMgm.OperateType;
import cn.caijiajia.aresjob.model.UserModel;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.aresjob.ares.domain.PlcMobileAccount;
import cn.caijiajia.aresjob.ares.domain.PlcMobileAccountLog;
import cn.caijiajia.aresjob.ares.mapper.PlcMobileAccountLogMapper;
import cn.caijiajia.aresjob.ares.mapper.PlcMobileAccountMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@Slf4j
public class MobileAccountRepository {
    @Resource
    private PlcMobileAccountMapper mobileAccountMapper;

    @Resource
    private PlcMobileAccountLogMapper logMapper;

    /**
     * 批量删除工作手机配置
     * 同时处理账户标记删除和创建/更新删除日志
     *
     * @param userName 手机账户userName
     * @param userModel 当前操作用户信息
     */
    public void deleteMobileAccountsByUserName(String userName, UserModel userModel) {
        if (org.apache.commons.lang3.StringUtils.isBlank(userName)) {
            return;
        }

        // 1. 查询该用户的所有非删除状态的工作手机配置
        Condition<PlcMobileAccount> queryCondition = new Condition<>(PlcMobileAccount.class);
        queryCondition.and()
                .andEqual(PlcMobileAccount::getStaffUserName, userName)
                .andEqual(PlcMobileAccount::getIsDeleted, 0);

        List<PlcMobileAccount> mobileAccounts = mobileAccountMapper.findAllByCondition(queryCondition);

        if (null == mobileAccounts || mobileAccounts.isEmpty()) {
            return;
        }

        // 2. 查询这些账户的所有关联日志
        Condition<PlcMobileAccountLog> logQueryCondition = new Condition<>(PlcMobileAccountLog.class);
        List<Long> mobileAccountIds = mobileAccounts.stream()
                .map(PlcMobileAccount::getId)
                .collect(Collectors.toList());
        logQueryCondition.and()
                .andIn(PlcMobileAccountLog::getMobileAccountId, mobileAccountIds)
                .andEqual(PlcMobileAccountLog::getIsDeleted, 0);
        List<PlcMobileAccountLog> existingLogs = logMapper.findAllByCondition(logQueryCondition);

        Date now = new Date();

        // 3. 更新账户为删除状态
        PlcMobileAccount updateData = new PlcMobileAccount();
        updateData.setIsDeleted(1);
        updateData.setMobileNumber("");
        updateData.setMobileNumber2("");
        updateData.setUpdatedAt(now);
        updateData.setUpdatedBy(userModel.getUserName());

        Condition<PlcMobileAccount> updateCondition = new Condition<>(PlcMobileAccount.class);
        updateCondition.and()
                .andEqual(PlcMobileAccount::getStaffUserName, userName)
                .andEqual(PlcMobileAccount::getIsDeleted, 0);
        mobileAccountMapper.update(updateData, updateCondition);

        // 4. 标记现有日志为删除状态
        if (null != existingLogs && !existingLogs.isEmpty()) {
            PlcMobileAccountLog logUpdateData = new PlcMobileAccountLog();
            logUpdateData.setIsDeleted(1);
            logUpdateData.setUpdatedAt(now);
            logUpdateData.setInvalidDate(now);

            Condition<PlcMobileAccountLog> logUpdateCondition = new Condition<>(PlcMobileAccountLog.class);
            logUpdateCondition.and()
                    .andIn(PlcMobileAccountLog::getMobileAccountId, mobileAccountIds)
                    .andEqual(PlcMobileAccountLog::getIsDeleted, 0);
            logMapper.update(logUpdateData, logUpdateCondition);
        }

        // 5. 为每个账户创建删除日志
        List<PlcMobileAccountLog> newLogs = new ArrayList<>();
        for (PlcMobileAccount mobileAccount : mobileAccounts) {
            PlcMobileAccountLog log = new PlcMobileAccountLog();
            BeanUtils.copyProperties(mobileAccount, log);
            log.setId(null);
            log.setCreatedAt(now);
            log.setCreatedBy(userModel.getUserName());
            log.setUpdatedBy(userModel.getUserName());
            log.setMobileAccountId(mobileAccount.getId());
            log.setChangeType(OperateType.DELETE.toString());
            log.setIsDeleted(0);
            newLogs.add(log);
        }

        // 6. 批量保存新的删除日志
        if (!newLogs.isEmpty()) {
            logMapper.saveAllByHints(newLogs, null);
        }
    }

    public void deleteMobileByUserId(String userName, UserModel userModel){
        /**
         * 查询手机号
         */
        Condition<PlcMobileAccount> graphCondition = new Condition<>(PlcMobileAccount.class);
        graphCondition.and()
                .andEqual(PlcMobileAccount::getStaffUserName, userName)
                .andEqual(PlcMobileAccount::getIsDeleted, 0);

        List<PlcMobileAccount> allByCondition = mobileAccountMapper.findAllByCondition(graphCondition);

        if(null == allByCondition || allByCondition.size() == 0){
            return;
        }

        /**
         * 逻辑删除手机号绑定关联
         */
        PlcMobileAccount plcMobileAccount = new PlcMobileAccount();
        plcMobileAccount.setIsDeleted(1);
        plcMobileAccount.setMobileNumber("");
        plcMobileAccount.setMobileNumber2("");
        plcMobileAccount.setUpdatedBy(userModel.getUserName());

        Condition<PlcMobileAccount> updateCondition = new Condition<>(PlcMobileAccount.class);
        updateCondition.and()
                .andEqual(PlcMobileAccount::getStaffUserName, userName);

        mobileAccountMapper.update(plcMobileAccount, updateCondition);


        /**
         * 记录流水
         * 保存日志
         */
        PlcMobileAccount account = allByCondition.get(0);
        PlcMobileAccountLog plcMobileAccountLog = new PlcMobileAccountLog();
        BeanUtils.copyProperties(account, plcMobileAccountLog);
        plcMobileAccountLog.setId(null);
        plcMobileAccountLog.setChangeType(OperateType.DELETE.toString());
        plcMobileAccountLog.setMobileAccountId(account.getId());
        plcMobileAccountLog.setStaffUserName(account.getStaffUserName());
        plcMobileAccountLog.setMobileSupplier(account.getMobileSupplier());
        plcMobileAccountLog.setMobileAccount(account.getMobileAccount());
        plcMobileAccountLog.setDeviceId(account.getDeviceId());
        plcMobileAccountLog.setMobileNumber(account.getMobileNumber());
        plcMobileAccountLog.setCreatedBy(userModel.getUserName());
        plcMobileAccountLog.setUpdatedBy(userModel.getUserName());

        logMapper.save(plcMobileAccountLog);

    }


}
