package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.SmsChatRecordMainMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.SmsChatRecordMain;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * @author sukailiang
 * @version 1.0
 * @date 2022/04/08
 */
@Repository
public class SmsChatRecordMainBORepository {
    @Autowired
    private SmsChatRecordMainMapper smsChatRecordMainMapper;

    public Integer add(SmsChatRecordMain smsChatRecordMain) {
        if (Objects.nonNull(smsChatRecordMain)) {
            return smsChatRecordMainMapper.save(smsChatRecordMain);
        }
        return 0;
    }

    public Integer addAll(List<SmsChatRecordMain> smsChatRecordMains) {
        if (CollectionUtils.isNotEmpty(smsChatRecordMains)) {
            return smsChatRecordMainMapper.saveAll(smsChatRecordMains);
        }
        return 0;
    }

    public SmsChatRecordMain loadBySessionId(String sessionId) {
        Condition<SmsChatRecordMain> condition = new Condition<>(SmsChatRecordMain.class);
        condition.and().andEqual(SmsChatRecordMain::getId, sessionId);
        return smsChatRecordMainMapper.findOne(condition);
    }

    public SmsChatRecordMain loadByCondition(SmsChatRecordMain request) {
        Condition<SmsChatRecordMain> condition = new Condition<>(SmsChatRecordMain.class);
        condition.and().andEqual(SmsChatRecordMain::getUid, StringUtils.isNotEmpty(request.getUid()) ? request.getUid() : "");
        condition.and().andEqual(SmsChatRecordMain::getStaffId, StringUtils.isNotEmpty(request.getStaffId()) ? request.getStaffId() : "");
        condition.and().andEqual(SmsChatRecordMain::getBeginTime, request.getBeginTime());
        condition.and().andEqual(SmsChatRecordMain::getEndTime, request.getEndTime());
        return smsChatRecordMainMapper.findOne(condition);
    }

    public List<SmsChatRecordMain> loadTodayDatas() {
        Condition<SmsChatRecordMain> graphCondition = new Condition<>(SmsChatRecordMain.class);
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(new Date().getTime()), ZoneId.systemDefault());
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        graphCondition.and()
                .andGreaterThanEqual(SmsChatRecordMain::getCreatedAt, Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()));
        List<SmsChatRecordMain> smsChatRecordMainList = smsChatRecordMainMapper.findAllByCondition(graphCondition);
        return smsChatRecordMainList;

    }
}
