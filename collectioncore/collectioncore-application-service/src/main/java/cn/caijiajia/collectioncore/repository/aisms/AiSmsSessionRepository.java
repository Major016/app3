package cn.caijiajia.collectioncore.repository.aisms;

import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aisms.AiSmsSessionMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aisms.AiSmsSession;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;

/**
 * AiSmsSessionBoRepository
 * @author liuxiang2640
 * @date 2024/4/25
 */
@Slf4j
@Repository
public class AiSmsSessionRepository {

    @Resource
    private AiSmsSessionMapper aiSmsSessionMapper;

    /**
     * save会话记录
     * @param aiSmsSession 会话记录
     */
    public void save(AiSmsSession aiSmsSession) {
        aiSmsSessionMapper.save(aiSmsSession);
    }

    /**
     * getBySessionId  (sessionId 建立索引)
     * @param sessionId 会话id
     * @return AiSmsSession
     */
    public AiSmsSession getBySessionId(String sessionId) {
        Condition<AiSmsSession> graphCondition = new Condition<>(AiSmsSession.class);
        graphCondition.and()
                .andEqual(AiSmsSession::getSessionId, sessionId);
        return aiSmsSessionMapper.findOne(graphCondition);
    }

    /**
     * 更新会话
     * @param aiSmsSession 会话更新记录
     */
    public void updateById(AiSmsSession aiSmsSession) {
        aiSmsSessionMapper.updateByPrimaryKey(aiSmsSession);
    }

    /**
     * 原子更新回复次数
     * @param id ID
     */
    public void updateReceiveCount(Long id) {
        aiSmsSessionMapper.updateReceiveCount(id);
    }
}
