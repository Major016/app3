package cn.caijiajia.textengine.service;

import cn.caijiajia.textengine.common.constants.ExtendDataParams;
import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.common.enums.OpenAiRoleEnum;
import cn.caijiajia.textengine.common.req.api.ChatCompletionReq;
import cn.caijiajia.textengine.repository.MessageRepository;
import cn.caijiajia.textengine.repository.pojo.TextEngineMessage;
import cn.caijiajia.textengine.util.OpenAiIdGeneratorUtils;
import cn.caijiajia.textengine.util.SpringContextUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Pair;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 消息服务
 * 负责消息的创建、更新和查询
 */
@Slf4j
@Service
public class MessageService {


    @Autowired
    protected CacheService cacheService;


    @Resource
    private MessageRepository messageRepository;


    /**
     *
     * todo 逻辑需要修改
     *
     * 处理对话上下文，并获取所有上下文，最后一条为最新的
     *
     * @param context context
     * @param request request
     * @return List<TextEngineMessage>
     */
    public List<TextEngineMessage> chatContent(Context context, ChatCompletionReq request) {
        long startTime = System.currentTimeMillis();
        String traceId = "chatContent_" + context.getSessionId().substring(0, 8);
        log.info("[MessageService][{}][START] sessionId={}, messageId={}", traceId, context.getSessionId(), context.getMessageId());

        List<ChatCompletionReq.Message> messages = request.getMessages();

        if (CollectionUtils.isEmpty(messages)) {
            log.info("[MessageService][{}][END] messages empty, cost={}ms", traceId, System.currentTimeMillis() - startTime);
            return Collections.emptyList();
        }

        // 性能优化：从后向前遍历，找到最后一条 assistant 消息（避免 IntStream + lambda）
        String robotRealMsg = StringUtils.EMPTY;
        for (int i = messages.size() - 1; i >= 0; i--) {
            ChatCompletionReq.Message msg = messages.get(i);
            if (msg != null && OpenAiRoleEnum.ASSISTANT.getRoleValue().equals(msg.getRole())) {
                robotRealMsg = StringUtils.defaultString(msg.getContent()).trim();
                break;
            }
        }

        if (log.isDebugEnabled()) {
            log.debug("[MessageService][{}][Step1] extract robotRealMsg, length={}", traceId, robotRealMsg.length());
        }

        //解析对话内容
        List<Pair<String, String>> pairMessages = this.parseMessages(messages);
        if (log.isDebugEnabled()) {
            log.debug("[MessageService][{}][Step2] parseMessages done, pairsSize={}, cost={}ms",
                    traceId, pairMessages.size(), System.currentTimeMillis() - startTime);
        }

        //最新的一条对话数据
        Pair<String, String> pairMessage = pairMessages.get(pairMessages.size() - 1);

        //转换为表对象
        TextEngineMessage newMessage = this.openAiPairConvert(context, pairMessage, true);

        //预先把机器人回答的 id 生成好，openAi 协议返回需要
        String robotChatUuid = OpenAiIdGeneratorUtils.generateChatCompletionId();
        newMessage.setRobotChatUuid(robotChatUuid);
        context.addExtendData(ExtendDataParams.ROBOT_CHAT_UUID, robotChatUuid);

        //缓存的上下文 || 缓存没有使用数据库的
        List<TextEngineMessage> messageCache = cacheService.getMessageCache(context.getSessionId());
        if (log.isDebugEnabled()) {
            log.debug("[MessageService][{}][Step3] cache getMessageCache, cacheSize={}, cost={}ms",
                    traceId, messageCache != null ? messageCache.size() : 0, System.currentTimeMillis() - startTime);
        }

        MessageService messageService = SpringContextUtil.getBean(MessageService.class);

        //历史对话，缓存存在
        if (CollectionUtils.isNotEmpty(messageCache)) {
            if (log.isDebugEnabled()) {
                log.debug("[MessageService][{}][Step4] cache hit, check same call or update", traceId);
            }

            TextEngineMessage textEngineMessage = messageCache.get(messageCache.size() - 1);
            //同一条消息调用多次
            if (context.getSessionId().equals(textEngineMessage.getSessionId())
                    && context.getMessageId().equals(textEngineMessage.getMessageId())) {

                textEngineMessage.setUserContent(newMessage.getUserContent());
                //更新缓存
                cacheService.updateMessageCache(context.getSessionId(), messageCache);
                messageService.onlyUpdateMessagesByMessageId(textEngineMessage);
                log.info("[MessageService][{}][END] same call update, cache hit, totalCost={}ms", traceId, System.currentTimeMillis() - startTime);
                return messageCache;
            }

            //更新当前最后一条的机器人数据
            if (StringUtils.isNotBlank(robotRealMsg)) {
                textEngineMessage.setRobotContent(robotRealMsg);
            }

            messageCache.add(newMessage);
            //更新缓存
            cacheService.updateMessageCache(context.getSessionId(), messageCache);
            //保存数据库
            messageService.saveMessageAsync(newMessage, robotRealMsg);
            log.info("[MessageService][{}][END] append and save async, totalCost={}ms", traceId, System.currentTimeMillis() - startTime);
            return messageCache;
        }

        if (log.isDebugEnabled()) {
            log.debug("[MessageService][{}][Step5] cache miss, build init list", traceId);
        }

        //缓存和数据库都没有
        List<TextEngineMessage> initMessageList = new ArrayList<>(pairMessages.size());
        int pairSize = pairMessages.size();

        // 性能优化：减少临时变量，直接在循环中处理
        for (int i = 0; i < pairSize; i++) {
            Pair<String, String> pair = pairMessages.get(i);

            //不是最后一条
            if (i != pairSize - 1) {
                initMessageList.add(this.openAiPairConvert(context, pair, false));
            } else {
                //最后一条设置 msgId 与机器人回复 id
                TextEngineMessage textEngineMessage = this.openAiPairConvert(context, pair, true);
                textEngineMessage.setRobotChatUuid(OpenAiIdGeneratorUtils.generateChatCompletionId());
                initMessageList.add(textEngineMessage);
            }
        }

        //保存缓存
        cacheService.updateMessageCache(context.getSessionId(), initMessageList);
        //异步保存上下文
        messageService.saveMessagesAsync(initMessageList);
        log.info("[MessageService][{}][END] init new list and save async, totalCost={}ms", traceId, System.currentTimeMillis() - startTime);
        return initMessageList;
    }


    /**
     * 解析上下 openAi 上下文，以用户说话为切个点（性能优化版）
     * Pair.first = 用户说的
     * Pair.second = 机器人说的
     *
     * @param messages openAi 上下文
     * @return List<Pair < String, String>>
     */
    private List<Pair<String, String>> parseMessages(List<ChatCompletionReq.Message> messages) {
        long startTime = System.currentTimeMillis();

        // 性能优化：预分配结果列表大小（messages.size() / 2 通常是合理的估计）
        List<Pair<String, String>> result = new ArrayList<>(messages.size() / 2 + 1);

        // 性能优化：一次遍历完成所有操作，避免多次创建临时列表
        int size = messages.size();
        boolean hasAssistantOpening = false;
        int processStartIndex = 0;

        // 步骤 1：快速检查是否有 assistant 开场
        if (size > 0 && OpenAiRoleEnum.ASSISTANT.getRoleValue().equals(messages.get(0).getRole())) {
            result.add(Pair.of(StringUtils.EMPTY, StringUtils.defaultString(messages.get(0).getContent())));
            hasAssistantOpening = true;
            processStartIndex = 1;
        }

        // 步骤 2：一次遍历处理所有有效消息
        String userRole = OpenAiRoleEnum.USER.getRoleValue();
        String assistantRole = OpenAiRoleEnum.ASSISTANT.getRoleValue();

        int i = processStartIndex;
        while (i < size) {
            ChatCompletionReq.Message msg = messages.get(i);
            String role = msg.getRole();

            // 跳过非 user/assistant 消息
            if (!userRole.equals(role) && !assistantRole.equals(role)) {
                i++;
                continue;
            }

            // 找到 user 消息
            if (userRole.equals(role)) {
                String userContent = StringUtils.defaultString(msg.getContent());
                String robotContent = StringUtils.EMPTY;

                // 检查下一条是否是 assistant 消息
                if (i + 1 < size && assistantRole.equals(messages.get(i + 1).getRole())) {
                    robotContent = StringUtils.defaultString(messages.get(i + 1).getContent());
                    i += 2; // 当前 user 消息 + 下一条 assistant 消息
                } else {
                    i++; // 仅当前 user 消息
                }

                result.add(Pair.of(userContent, robotContent));
            } else {
                // assistant 消息（但前面没有对应的 user 消息，跳过）
                i++;
            }
        }

        if (log.isDebugEnabled()) {
            log.debug("[MessageService][parseMessages] END, resultSize={}, cost={}ms", result.size(), System.currentTimeMillis() - startTime);
        }

        return result.isEmpty() ? Collections.emptyList() : result;
    }


    /**
     * 将 openAi 协议的上下文转为数据表结构
     *
     * @param context     context
     * @param pair        pair
     * @param isCurrMsgId 是否为当前数据的 msgId
     * @return List<TextEngineMessage>
     */
    private TextEngineMessage openAiPairConvert(Context context, Pair<String, String> pair, boolean isCurrMsgId) {

        String robotRelationId = context.getExtendData(ExtendDataParams.LLM_ID, String.class);

        TextEngineMessage textEngineMessage = new TextEngineMessage();
        textEngineMessage.setRobotUuid(context.getRobotUuid());
        textEngineMessage.setRelationUuid(StringUtils.defaultString(robotRelationId));
        textEngineMessage.setSessionId(context.getSessionId());
        String messageId = StringUtils.EMPTY;
        if (isCurrMsgId) {
            messageId = context.getMessageId();
        }
        textEngineMessage.setMessageId(messageId);
        textEngineMessage.setUid(StringUtils.defaultString(context.getExtendData(ExtendDataParams.UID, String.class)));
        textEngineMessage.setExtendedData(StringUtils.EMPTY);
        textEngineMessage.setModelContent(StringUtils.EMPTY);
        textEngineMessage.setUserContent(pair.getFirst());
        textEngineMessage.setRobotContent(pair.getSecond());
        textEngineMessage.setGreetingUuid(StringUtils.defaultString(context.getExtendData(ExtendDataParams.GREETING_UID, String.class)));
        textEngineMessage.setAccessorCode(context.getAccessorCode());
        return textEngineMessage;
    }


    /**
     * 保存消息列表
     *
     * @param messages 消息列表
     */
    @Async("ioAsyncExecutor")
    public void saveMessagesAsync(List<TextEngineMessage> messages) {
        long startTime = System.currentTimeMillis();

        if (CollectionUtils.isEmpty(messages)) {
            return;
        }
        try {
            messageRepository.saveMessages(messages);
        } catch (Exception e) {
            log.error("[MessageService][saveMessagesAsync] Exception, cost={}ms", System.currentTimeMillis() - startTime, e);
        }
    }


    /**
     * 保存开场白消息
     *
     * @param message 消息对象
     */
    public void saveGreetingMessage(TextEngineMessage message) {
        long startTime = System.currentTimeMillis();

        if (Objects.isNull(message)) {
            return;
        }

        try {
            messageRepository.saveMessage(message);
        } catch (Exception e) {
            log.error("[MessageService][saveMessageAsync] Exception, sessionId={}, messageId={}, cost={}ms",
                    message.getSessionId(), message.getMessageId(), System.currentTimeMillis() - startTime, e);
        }
    }


    /**
     * 保存单条消息
     *
     * @param message    消息对象
     * @param robotRealMsg 机器人真实的播出内容，可能函打断标识
     */
    @Async("ioAsyncExecutor")
    public void saveMessageAsync(TextEngineMessage message, String robotRealMsg) {
        long startTime = System.currentTimeMillis();

        if (Objects.isNull(message)) {
            return;
        }

        try {
            if (StringUtils.isNotBlank(robotRealMsg)) {
                TextEngineMessage oneMessageBySessionId = messageRepository.findOneMessageBySessionId(message.getSessionId());
                if (Objects.nonNull(oneMessageBySessionId)) {
                    oneMessageBySessionId.setRobotContent(robotRealMsg);
                    messageRepository.updateMessages(oneMessageBySessionId);
                    if (log.isDebugEnabled()) {
                        log.debug("[MessageService][saveMessageAsync] update robotContent, cost={}ms", System.currentTimeMillis() - startTime);
                    }
                }
            }
            messageRepository.saveMessage(message);
        } catch (Exception e) {
            log.error("[MessageService][saveMessageAsync] Exception, sessionId={}, messageId={}, cost={}ms",
                    message.getSessionId(), message.getMessageId(), System.currentTimeMillis() - startTime, e);
        }
    }


    /**
     * messId 更新单条消息
     *
     * @param message 消息对象
     */
    @Async("ioAsyncExecutor")
    public void updateMessagesByMessageId(TextEngineMessage message) {
        if (Objects.isNull(message)) {

            return;
        }

        try {
            messageRepository.updateMessagesByMessageId(message, message.getSessionId(), message.getMessageId());
            //数据库上下文
            List<TextEngineMessage> messageBySessionId = messageRepository.findMessageBySessionId(message.getSessionId());
            //更新缓存
            cacheService.updateMessageCache(message.getSessionId(), messageBySessionId);
        } catch (Exception e) {
            log.error("[MessageService][updateMessagesByMessageId] Exception, message = {}", JSON.toJSONString(message));
        }
    }


    /**
     * messId 更新单条消息
     *
     * @param message 消息对象
     */
    @Async("ioAsyncExecutor")
    public void onlyUpdateMessagesByMessageId(TextEngineMessage message) {
        if (Objects.isNull(message)) {
            return;
        }
        try {
            messageRepository.updateMessagesByMessageId(message, message.getSessionId(), message.getMessageId());
        } catch (Exception e) {
            log.error("[MessageService][onlyUpdateMessagesByMessageId] Exception, message = {}", JSON.toJSONString(message));
        }
    }




}
