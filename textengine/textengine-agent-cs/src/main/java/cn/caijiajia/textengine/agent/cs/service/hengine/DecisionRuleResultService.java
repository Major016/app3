package cn.caijiajia.textengine.agent.cs.service.hengine;

import cn.caijiajia.henginesdk.api.HEngineInvokeClient;
import cn.caijiajia.henginesdk.common.DecisionInvokeRequest;
import cn.caijiajia.henginesdk.common.DecisionInvokeResponse;
import cn.caijiajia.henginesdk.common.DecisionResponse;
import cn.caijiajia.textengine.agent.cs.agent.extension.hengine.RuleResultCacheManager;
import cn.caijiajia.textengine.agent.cs.config.CsAgentConfigs;
import cn.caijiajia.textengine.common.constants.ExtendDataParams;
import cn.caijiajia.textengine.common.domain.Context;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * 决策规则结果服务
 *
 * <p>负责调用 HEngine 决策引擎，处理规则执行结果并缓存到 Redis</p>
 *
 * <p>核心功能：</p>
 * <ul>
 *   <li>���用 HEngine 决策引擎执行规则</li>
 *   <li>从决策响应中提取 tags 信息</li>
 *   <li>将 tags 按 messageId 和 sessionId 两个维度缓存到 Redis</li>
 * </ul>
 *
 * @author claude
 * @date 2026-03-18
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class DecisionRuleResultService {

    private final HEngineInvokeClient hEngineInvokeClient;
    private final RuleResultCacheManager ruleResultCacheManager;
    private final CsAgentConfigs csAgentConfigs;

    /**
     * 执行 HEngine 规则并缓存结果
     * <p>在执行大模型 ReAct 循环前，先调用 HEngine 执行规则引擎</p>
     * <p>规则执行结果保存到 Redis 中，按 messageId 和 sessionId 两个维度存储</p>
     *
     * @param context 上下文
     */
    public void executeRules(Context context) {
        String sessionId = context.getSessionId();
        String messageId = context.getMessageId();
        String userMessage = context.getUserCurrChatMessage();
        try {
            log.debug("开始执行 HEngine 规则: sessionId={}, messageId={}", sessionId, messageId);
            String hengineRuleKey = csAgentConfigs.getHengineRuleKey();
            if (StringUtils.isBlank(hengineRuleKey)) {
                log.debug("HEngine 规则key未配置，sessionId={}, messageId={}", sessionId, messageId);
                return;
            }

            // 1. 构建 HEngine 请求
            DecisionInvokeRequest request = new DecisionInvokeRequest();
            request.setDecisionKey(hengineRuleKey);
            HashMap<String, Object> requestParams = new HashMap<>();
            requestParams.put("content", userMessage);
            String userId = context.getExtendData(ExtendDataParams.UID, String.class);
            requestParams.put("uid", userId);
            request.setRequestParams(requestParams);
            request.setBizSerial(UUID.randomUUID().toString());

            // 2. 调用 HEngine 规则引擎
            DecisionResponse<DecisionInvokeResponse> response = hEngineInvokeClient.invoke(request);

            // 3. 处理响应并缓存结果
            if (response != null && response.getSuccess()) {
                processRuleResults(sessionId, messageId, response.getData());
            } else {
                log.warn("HEngine 规则执行失败: sessionId={}, messageId={}, response={}", sessionId, messageId, response);
            }
        } catch (Exception e) {
            // HEngine 调用失败不应影响主流程，仅记录日志
            log.warn("HEngine 规则执行异常: sessionId={}, messageId={}", sessionId, messageId, e);
        }
    }

    /**
     * 获取指定 sessionId 的 tags（去重汇总）
     *
     * @param sessionId 会话ID
     * @return tags 列表（去重），如果不存在返回空列表
     */
    public Map<String, String> getCacheBySession(String sessionId) {
        return ruleResultCacheManager.getCacheBySession(sessionId);
    }

    /**
     * 获取指定 messageId 的 tags
     *
     * @param messageId 消息ID
     * @return tags 列表，如果不存在返回空列表
     */
    public Map<String, String> getCacheByMessage(String messageId) {
        return ruleResultCacheManager.getCacheByMessage(messageId);
    }

    /**
     * 从 HEngine 响应中提取规则结果并保存到 Redis
     *
     * <p>执行逻辑：</p>
     * <ol>
     *   <li>从 DecisionInvokeResponse.resultDocuments（JSON 字符串）中提取所有字段</li>
     *   <li>将结果保存到 Redis 中，根据配置按 messageId 或 sessionId 维度存储</li>
     * </ol>
     *
     * @param sessionId 会话编号
     * @param messageId 消息ID
     * @param response  HEngine 响应
     */
    private void processRuleResults(String sessionId, String messageId, DecisionInvokeResponse response) {
        try {
            // 1. 从 resultDocuments 中提取规则结果
            String resultDocuments = response.getResultDocuments();
            if (StringUtils.isBlank(resultDocuments)) {
                log.debug("resultDocuments 为空，跳过处理: sessionId={}, messageId={}", sessionId, messageId);
                return;
            }

            // 2. 解析 resultDocuments JSON
            JSONObject resultObj = JSON.parseObject(resultDocuments);
            if (resultObj == null) {
                log.warn("resultDocuments 解析失败: sessionId={}, messageId={}", sessionId, messageId);
                return;
            }

            // 3. 保存规则结果到 Redis（根据配置按 messageId 或 sessionId 维度存储）
            ruleResultCacheManager.saveRuleResult(sessionId, messageId, resultObj);

        } catch (Exception e) {
            log.warn("处理 HEngine 规则结果失败: sessionId={}, messageId={}", sessionId, messageId, e);
        }
    }
}
