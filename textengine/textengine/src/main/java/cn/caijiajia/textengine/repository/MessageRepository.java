package cn.caijiajia.textengine.repository;

import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.textengine.common.constants.Constants;
import cn.caijiajia.textengine.repository.mapper.TextEngineMessageMapper;
import cn.caijiajia.textengine.repository.pojo.TextEngineMessage;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.stereotype.Repository;

import javax.annotation.Resource;
import java.util.List;
import java.util.Objects;

/**
 * 会话上下文Repository
 *
 * @author yaosongbing
 **/
@Repository
public class MessageRepository {


    @Resource
    private TextEngineMessageMapper textEngineMessageMapper;

    /**
     * 根据会话id获取所有的上下文
     *
     * @param sessionId 会话id
     * @return 对话上下文
     */
    public List<TextEngineMessage> findMessageBySessionId(String sessionId) {
        Condition<TextEngineMessage> condition = new Condition<>(TextEngineMessage.class);
        condition.and().andEqual(TextEngineMessage::getSessionId, sessionId)
                .andEqual(TextEngineMessage::getIsDeleted, NumberUtils.INTEGER_ZERO);
        return textEngineMessageMapper.findAllByCondition(condition);
    }


    /**
     * 据会话id获取最近的一条上下文
     *
     * @param sessionId sessionId
     * @return TextEngineMessage
     */
    public TextEngineMessage findOneMessageBySessionId(String sessionId) {
        Condition<TextEngineMessage> condition = new Condition<>(TextEngineMessage.class);
        condition.and().andEqual(TextEngineMessage::getSessionId, sessionId)
                .andEqual(TextEngineMessage::getIsDeleted, NumberUtils.INTEGER_ZERO);

        Hints<TextEngineMessage> hints = new Hints<>();
        hints.addSort(TextEngineMessage::getId, Direction.DESC)
                .limit(1);

        List<TextEngineMessage> textEngineMessageList = textEngineMessageMapper.findAllByConditionHints(condition, hints);
        if (CollectionUtils.isNotEmpty(textEngineMessageList)) {
            return textEngineMessageList.get(0);
        }

        return null;
    }





    /**
     * 保存消息列表
     *
     * @param messages 消息列表
     */
    public void saveMessages(List<TextEngineMessage> messages) {
        if (CollectionUtils.isEmpty(messages)) {
            return;
        }
        textEngineMessageMapper.saveAll(messages);
    }


    /**
     * 保存单条消息
     *
     * @param message 消息对象
     */
    public void saveMessage(TextEngineMessage message) {
        if (Objects.isNull(message)) {
            return;
        }
        textEngineMessageMapper.save(message);
    }


    /**
     * 主键更新消息
     *
     * @param message message
     */
    public void updateMessages(TextEngineMessage message) {
        if (Objects.isNull(message)) {
            return;
        }
        textEngineMessageMapper.updateByPrimaryKey(message);
    }


    /**
     * 消息id更新消息
     * @param sessionId sessionId
     * @param message message
     * @param messageId messageId
     */
    public void updateMessagesByMessageId(TextEngineMessage message, String sessionId, String messageId) {
        if (Objects.isNull(message) || StringUtils.isBlank(messageId)) {
            return;
        }
        Condition<TextEngineMessage> condition = new Condition<>(TextEngineMessage.class);
        condition.and().andEqual(TextEngineMessage::getSessionId, sessionId);
        condition.and().andEqual(TextEngineMessage::getMessageId, messageId);
        textEngineMessageMapper.update(message,condition);
    }


    /**
     * 查询开场白信息
     *
     * @param greetingId greetingId
     * @return TextEngineMessage
     */
    public TextEngineMessage findOneFirstByGreeting(String greetingId) {
        if (Objects.isNull(greetingId)) {
            return null;
        }

        Condition<TextEngineMessage> condition = new Condition<>(TextEngineMessage.class);
        condition.and().andEqual(TextEngineMessage::getGreetingUuid, greetingId);
        condition.and().andEqual(TextEngineMessage::getAccessorCode, Constants.SHU_HE_GREETING);
        Hints<TextEngineMessage> hints = new Hints<>();
        hints.addSort(TextEngineMessage::getId, Direction.ASC);
        hints.limit(1);

        List<TextEngineMessage> allByConditionHints = textEngineMessageMapper.findAllByConditionHints(condition, hints);

        if (CollectionUtils.isNotEmpty(allByConditionHints)) {
            return allByConditionHints.get(0);
        }


        return null;

    }





}
