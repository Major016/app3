package cn.caijiajia.collectioncore.repository.cycle;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.cycle.WechatChatRecordMainMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.cycle.WechatChatRecordMain;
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
public class WechatChatRecordMainBORepository {
    @Autowired
    private WechatChatRecordMainMapper wechatChatRecordMainMapper;

    public Integer add(WechatChatRecordMain wechatChatRecordMain) {
        if (Objects.nonNull(wechatChatRecordMain)) {
            return wechatChatRecordMainMapper.save(wechatChatRecordMain);
        }
        return 0;
    }

    public Integer addAll(List<WechatChatRecordMain> wechatChatRecordMains) {
        if (CollectionUtils.isNotEmpty(wechatChatRecordMains)) {
            return wechatChatRecordMainMapper.saveAll(wechatChatRecordMains);
        }
        return 0;
    }

    public WechatChatRecordMain loadBySessionId(String sessionId) {
        Condition<WechatChatRecordMain> condition = new Condition<>(WechatChatRecordMain.class);
        condition.and().andEqual(WechatChatRecordMain::getId, sessionId);
        return wechatChatRecordMainMapper.findOne(condition);
    }

    public WechatChatRecordMain loadByCondition(WechatChatRecordMain request) {
        Condition<WechatChatRecordMain> condition = new Condition<>(WechatChatRecordMain.class);
        condition.and().andEqual(WechatChatRecordMain::getUid, StringUtils.isNotEmpty(request.getUid()) ? request.getUid() : "");
        condition.and().andEqual(WechatChatRecordMain::getStaffId, StringUtils.isNotEmpty(request.getStaffId()) ? request.getStaffId() : "");
        condition.and().andEqual(WechatChatRecordMain::getBeginTime, request.getBeginTime());
        condition.and().andEqual(WechatChatRecordMain::getEndTime, request.getEndTime());
        return wechatChatRecordMainMapper.findOne(condition);
    }

    public List<WechatChatRecordMain> loadTodayDatas() {
        Condition<WechatChatRecordMain> graphCondition = new Condition<>(WechatChatRecordMain.class);
        LocalDateTime localDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(new Date().getTime()), ZoneId.systemDefault());
        LocalDateTime startOfDay = localDateTime.with(LocalTime.MIN);
        graphCondition.and()
                .andGreaterThanEqual(WechatChatRecordMain::getCreatedAt, Date.from(startOfDay.atZone(ZoneId.systemDefault()).toInstant()));
        List<WechatChatRecordMain> wechatChatRecordMainList = wechatChatRecordMainMapper.findAllByCondition(graphCondition);
        return wechatChatRecordMainList;

    }
}
