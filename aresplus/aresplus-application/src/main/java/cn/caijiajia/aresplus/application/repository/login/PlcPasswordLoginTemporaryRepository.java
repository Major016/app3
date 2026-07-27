package cn.caijiajia.aresplus.application.repository.login;

import cn.caijiajia.aresplus.application.utils.DateUtils;
import cn.caijiajia.aresplus.dto.common.Constants;
import cn.caijiajia.aresplus.infrastructure.mapper.PlcPasswordLoginTemporaryMapper;
import cn.caijiajia.aresplus.infrastructure.pojo.PlcPasswordLoginTemporary;
import cn.caijiajia.collectionbase.enums.UsedStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.Date;

/**
 * PlcPasswordLoginTemporaryRepository
 *
 * @author shijianpeng
 */
@Slf4j
@Repository
public class PlcPasswordLoginTemporaryRepository {
    @Resource
    private PlcPasswordLoginTemporaryMapper plcPasswordLoginTemporaryMapper;

    /**
     * 增加当日账号密码临时登录机会
     *
     * @param userId   用户Id
     * @param userName 用户名
     * @param reason   原因
     */
    public void addTodayPasswdLoginTemporary(Long userId, String userName, String reason) {
        // 当日已有机会的，则不在重复发放
        int count = this.getTodayPasswdLoginTemporaryTimes(userId);
        if (count > 0) {
            return;
        }
        // 发放
        this.addPasswdLoginTemporary(userId, userName, reason);
    }

    /**
     * 增加账号密码临时登录机会
     *
     * @param userId   用户Id
     * @param userName 用户名
     * @param reason   原因
     */
    private void addPasswdLoginTemporary(Long userId, String userName, String reason) {
        PlcPasswordLoginTemporary plcPasswordLoginTemporary = new PlcPasswordLoginTemporary();
        plcPasswordLoginTemporary.setUserId(userId);
        plcPasswordLoginTemporary.setUserName(userName);
        plcPasswordLoginTemporary.setReason(reason);
        plcPasswordLoginTemporary.setStatus(UsedStatus.UNUSED.getCode());
        plcPasswordLoginTemporary.setCreatedBy(Constants.SYSTEM_STR);
        plcPasswordLoginTemporary.setUpdatedBy(Constants.SYSTEM_STR);
        int row = plcPasswordLoginTemporaryMapper.insertSelective(plcPasswordLoginTemporary);
        log.info("add password login temporary,userId:{},row:{}", userId, row);
    }

    /**
     * 今日是否还有临时账号密码登录次数
     *
     * @param userId 用户Id
     * @return int
     */
    public int getTodayPasswdLoginTemporaryTimes(Long userId) {
        // 今日开始日期
        Date startDate = DateUtils.getTimeAtStartOfDay(new Date());
        return plcPasswordLoginTemporaryMapper.countByParam(userId, UsedStatus.UNUSED.getCode(), startDate);
    }

    /**
     * 账号密码临时登录机会取消或使用
     *
     * @param userId    用户Id
     * @param newStatus 新状态
     * @return int
     */
    public int updatePasswdLoginTemporary(Long userId, String newStatus) {
        // 今日开始日期
        Date startDate = DateUtils.getTimeAtStartOfDay(new Date());
        // 从待使用，更新为newStatus
        return plcPasswordLoginTemporaryMapper.updateByUserIdAndStatus(userId, newStatus, UsedStatus.UNUSED.getCode(), startDate);
    }
}