package cn.caijiajia.aresjob.job.impl;

import cn.caijiajia.aresjob.ares.mapper.PlcUserMapper;
import cn.caijiajia.aresjob.job.context.JobContext;
import cn.caijiajia.collectionbase.enums.AccountStatus;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 违规用户锁止账号
 *
 * @author shijianpeng
 */
@Slf4j
@Service
public class ViolationUserLockService {
    @Resource
    private PlcUserMapper plcUserMapper;
    @Resource
    private AresAutoLogoutService aresAutoLogoutService;

    /**
     * 锁止用户账号
     *
     * @param context 上下文
     */
    public void lockUser(JobContext context) {
        // 获取数据
        Integer shardingTotal = context.getShardingTotal();
        Integer shardingItem = context.getShardingItem();
        List<Long> userIdList = plcUserMapper.selectByAccountStatus(AccountStatus.WAIT_LOCK.getCode(), shardingTotal, shardingItem);
        if (CollectionUtils.isEmpty(userIdList)) {
            log.info("ViolationUserLockJob no data need deal, shardingTotal:{}, shardingItem:{}", shardingTotal, shardingItem);
            return;
        }
        // 登出
        userIdList.forEach(userId -> this.tryLockUser(context, userId));
        log.info("ViolationUserLockJob done,successDataNum:{},failedDataNum:{}", context.getSuccessDataNum(), context.getFailedDataNum());
    }

    /**
     * 锁止用户账号
     *
     * @param context 上下文
     * @param userId  用户ID
     */
    private void tryLockUser(JobContext context, Long userId) {
        try {
            // 更新用户状态为锁定
            int row = plcUserMapper.updateAccountStatusById(userId, AccountStatus.LOCKED.getCode(), AccountStatus.WAIT_LOCK.getCode());
            if (row == 0) {
                log.error("tryLockUser fail,userId:{}", userId);
                // 统计失败
                context.setFailedDataNum(context.getFailedDataNum() + 1);
                return;
            }
            // 登出
            aresAutoLogoutService.logout(String.valueOf(userId));
            // 统计成功
            context.setSuccessDataNum(context.getSuccessDataNum() + 1);
        } catch (Exception e) {
            // 统计失败
            log.error("tryLockUser error,userId:{}", userId, e);
            context.setFailedDataNum(context.getFailedDataNum() + 1);
        }
    }
}