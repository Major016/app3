package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AibotBaseMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotBase;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * AI 机器人服务
 *
 * @author wangdayong
 * @date 2025/04/25
 */
@Service
@Slf4j
public class AiBotService {
    @Autowired
    private AibotBaseMapper aibotBaseMapper;

    /**
     * 查询 AIBOT
     * @param aibotId aibot id
     * @return Title:机器人基础表
     */
    public AibotBase queryAibotBase(String aibotId) {
        Condition<AibotBase> condition = new Condition<>(AibotBase.class);
        condition.and().andEqual(AibotBase::getAibotId, aibotId);
        List<AibotBase> aibotBaseList = aibotBaseMapper.findAllByCondition(condition);
        return aibotBaseList.get(0);
    }
}
