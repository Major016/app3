package cn.caijiajia.aresplus.application.service.cloudmobile;


import cn.caijiajia.aresplus.dto.enums.DeleteStatus;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCloudMobileAccountLogMapper;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcCloudMobileAccountMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCloudMobileAccount;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcCloudMobileAccountLog;
import cn.caijiajia.redis.client.DistributedLock;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

/**
 * PlcCloudMobileAccountRepository
 * @Author: wangtianqi
 * @Date: 2024/11/26 18:35
 * @Project: aresjob
 */
@Repository
@Slf4j
public class PlcCloudMobileAccountService {

    private static final String DISTRIBUTE_LOCK_CONSTANT="ares:cloud_mobile_account:lock:";


    @Autowired
    private PlcCloudMobileAccountMapper plcCloudMobileAccountMapper;

    @Autowired
    private PlcCloudMobileAccountLogMapper plcCloudMobileAccountLogMapper;

    @Autowired
    private DistributedLock distributedLock;

    /**
     * 移除云账户号码
     * @param staffUserName 员工用户名
     * @param operator 操作人
     * return
     */
    public void removePlcCloudMobileAccount(String staffUserName, String operator) {
        try {
            // check 账户是否有云手机，有就硬删除
            PlcCloudMobileAccount checkAccount = plcCloudMobileAccountMapper.selectByStaffUserName(staffUserName, DeleteStatus.NO.getCode());
            if(checkAccount == null) {
                return;
            }
            String lockKey = DISTRIBUTE_LOCK_CONSTANT + staffUserName;
            distributedLock.lock(lockKey);
            try {
                plcCloudMobileAccountMapper.deleteByPrimaryKey(checkAccount.getId());
                PlcCloudMobileAccountLog accountLog = new PlcCloudMobileAccountLog();
                accountLog.setMobileAccount(checkAccount.getMobileAccount());
                accountLog.setStaffUserName(staffUserName);
                accountLog.setIsDeleted(true);
                accountLog.setCreatedBy(operator);
                // 记录日志
                plcCloudMobileAccountLogMapper.insertSelective(accountLog);
            } finally {
                distributedLock.unlock(lockKey);
            }
        } catch (Exception e) {
            log.error("removeCloudMobileAccount error,staffUserName:{}, operator:{}", staffUserName, operator, e);
        }


    }


}
