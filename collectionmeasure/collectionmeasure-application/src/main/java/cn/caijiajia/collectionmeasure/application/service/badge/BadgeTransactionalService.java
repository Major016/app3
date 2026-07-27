package cn.caijiajia.collectionmeasure.application.service.badge;

import cn.caijiajia.collectionmeasure.domain.enums.BadgeAchieveRecordStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.BadgeWearRecordLogStatusEnum;
import cn.caijiajia.collectionmeasure.domain.enums.ResponseCode;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeAchieveRecordDAO;
import cn.caijiajia.collectionmeasure.infrastructure.dao.BadgeWearRecordDAO;
import cn.caijiajia.collectionmeasure.infrastructure.mapper.BadgeWearRecordLogMapper;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeAchieveRecord;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeWearRecord;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeWearRecordExample;
import cn.caijiajia.collectionmeasure.infrastructure.pojo.BadgeWearRecordLog;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.github.kancyframework.validationplus.constraints.Regexps.userName;

/**
 * 徽章事务处理
 */
@Service
@Slf4j
public class BadgeTransactionalService {

    @Resource
    private BadgeWearRecordDAO badgeWearRecordDAO;

    @Resource
    private BadgeWearRecordLogMapper badgeWearRecordLogMapper;

    @Resource
    private BadgeAchieveRecordDAO badgeAchieveRecordDAO;


    /**
     * 取消佩戴
     * @param record record
     */
    @Transactional(rollbackFor = Exception.class)
    public void cancelWearBadge(BadgeWearRecord record) {
        String badgeKey = record.getBadgeKey();
        String badgeSerial = record.getAchieveNo();
        String userName = record.getUserName();
        Byte wearType = record.getWearType();
        //存在，先删除然后执行添加log表
        int deleted = badgeWearRecordDAO.deleteByPrimaryKey(record.getId());
        if (deleted != 1) {
            log.info("cancelWearBadge delete wearRecord fail。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}", badgeSerial, badgeKey, userName, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
        //然后新增log表
        Byte status = Byte.valueOf(BadgeWearRecordLogStatusEnum.CANCEL_WEAR.getCode());
        BadgeWearRecordLog badgeWearRecordLog = buildBadgeWearRecordLog(userName, record, status);
        int insert = badgeWearRecordLogMapper.insert(badgeWearRecordLog);
        if (insert == 0) {
            log.info("cancelWearBadge insert wearRecordLog fail。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}", badgeSerial, badgeKey, userName, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
    }

    /**
     * 移除佩戴
     * @param record record
     */
    @Transactional(rollbackFor = Exception.class)
    public void removeWearBadge(BadgeWearRecord record) {
        String badgeKey = record.getBadgeKey();
        String badgeSerial = record.getAchieveNo();
        String userName = record.getUserName();
        Byte wearType = record.getWearType();
        //存在，先删除然后执行添加log表
        int deleted = badgeWearRecordDAO.deleteByPrimaryKey(record.getId());
        if (deleted != 1) {
            log.info("cancelWearBadge delete wearRecord fail。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}", badgeSerial, badgeKey, userName, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
        //然后新增log表
        Byte status = Byte.valueOf(BadgeWearRecordLogStatusEnum.REMOVE_WEAR.getCode());
        BadgeWearRecordLog badgeWearRecordLog = buildBadgeWearRecordLog(userName, record, status);
        int insert = badgeWearRecordLogMapper.insert(badgeWearRecordLog);
        if (insert == 0) {
            log.info("cancelWearBadge insert wearRecordLog fail。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}", badgeSerial, badgeKey, userName, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
    }

    /**
     * 佩戴
     * @param badgeWearRecord badgeWearRecord
     */
    @Transactional(rollbackFor = Exception.class)
    public void wearBadge(BadgeWearRecord badgeWearRecord) {
        String badgeKey = badgeWearRecord.getBadgeKey();
        String badgeSerial = badgeWearRecord.getAchieveNo();
        String userName = badgeWearRecord.getUserName();
        Byte wearType = badgeWearRecord.getWearType();
        int insert = badgeWearRecordDAO.insert(badgeWearRecord);
        if (insert == 0) {
            log.info("wearBadge insert wearRecord fail。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}", badgeSerial, badgeKey, userName, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
        //然后新增log表
        Byte status = Byte.valueOf(BadgeWearRecordLogStatusEnum.WEAR.getCode());
        BadgeWearRecordLog badgeWearRecordLog = buildBadgeWearRecordLog(userName, badgeWearRecord, status);
        int logRes = badgeWearRecordLogMapper.insert(badgeWearRecordLog);
        if (logRes == 0) {
            log.info("wearBadge insert wearRecordLog fail。 badgeSerial:{}, badgeKey:{}, userName:{}, wearType:{}", badgeSerial, badgeKey, userName, wearType);
            throw new CjjClientException(ResponseCode.BADGE_WEAR_ERROR.getCode(), ResponseCode.BADGE_WEAR_ERROR.getMsg());
        }
    }

    /**
     * 回收徽章
     * @param badgeAchieveRecord badgeWearRecord
     */
    @Transactional(rollbackFor = Exception.class)
    public void recycleBadge(BadgeAchieveRecord badgeAchieveRecord) {
        //先更新徽章达成表
        Byte receivedStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.RECEIVED.getCode());
        Byte issuedStatus = Byte.valueOf(BadgeAchieveRecordStatusEnum.ISSUED.getCode());
        ArrayList<Byte> statusList = Lists.newArrayList(receivedStatus, issuedStatus);
        int updateStatusByRecycle = badgeAchieveRecordDAO.updateStatusByRecycle(badgeAchieveRecord, statusList);
        if (updateStatusByRecycle != 1) {
            log.info("recycleBadge update badgeAchieveRecord fail。 badgeSerial:{}", badgeAchieveRecord.getAchieveNo());
            throw new CjjClientException(ResponseCode.BADGE_RECYCLE_ERROR.getCode(), ResponseCode.BADGE_RECYCLE_ERROR.getMsg());
        }
        //查询出徽章的佩戴记录
        String userName = badgeAchieveRecord.getUserName();
        BadgeWearRecordExample example = new BadgeWearRecordExample();
        example.createCriteria().andAchieveNoEqualTo(badgeAchieveRecord.getAchieveNo())
                .andUserNameEqualTo(userName)
                .andWearTypeEqualTo((byte) 1);
        List<BadgeWearRecord> badgeWearRecords = badgeWearRecordDAO.selectByExample(example);
        //如果为空就直接返回
        if (CollectionUtils.isEmpty(badgeWearRecords)) {
            return;
        }
        //有的话，就删除
        BadgeWearRecord badgeWearRecord = badgeWearRecords.get(0);
        int deleted = badgeWearRecordDAO.deleteByPrimaryKey(badgeWearRecord.getId());
        if (deleted != 1) {
            log.info("recycleBadge delete wearRecord fail。 badgeSerial:{}", badgeAchieveRecord.getAchieveNo());
            throw new CjjClientException(ResponseCode.BADGE_RECYCLE_ERROR.getCode(), ResponseCode.BADGE_RECYCLE_ERROR.getMsg());
        }
        //然后新增log表
        Byte status = Byte.valueOf(BadgeWearRecordLogStatusEnum.RECYCLE.getCode());
        BadgeWearRecordLog badgeWearRecordLog = buildBadgeWearRecordLog(userName, badgeWearRecord, status);
        badgeWearRecordLogMapper.insert(badgeWearRecordLog);
    }



    /**
     * 构建log表数据
     * @param userName  userName
     * @param record    record
     * @return BadgeWearRecordLog
     */
    private BadgeWearRecordLog buildBadgeWearRecordLog(String userName, BadgeWearRecord record, Byte status) {
        BadgeWearRecordLog log = new BadgeWearRecordLog();
        Date now = new Date();
        log.setCreatedAt(now);
        log.setUpdatedAt(now);
        log.setOperateName(userName);
        log.setBadgeKey(record.getBadgeKey());
        log.setAchieveNo(record.getAchieveNo());
        log.setWearTime(record.getWearTime());
        log.setWearType(record.getWearType());
        log.setTenantCode(record.getTenantCode());
        log.setUserName(record.getUserName());
        log.setStatus(status);
        return log;
    }
}
