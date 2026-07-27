package cn.caijiajia.textengine.knowledge.rule.handler.impl;

import cn.caijiajia.kbcore.common.dto.MindMapNodeDTO;
import cn.caijiajia.knowledgebase.bo.QAAnswerDom;
import cn.caijiajia.knowledgebase.bo.QAChannel;
import cn.caijiajia.knowledgebase.enums.KnowType;
import cn.caijiajia.knowledgebase.vo.req.CommonReq;
import cn.caijiajia.knowledgebase.vo.resp.SingleDataResp;
import cn.caijiajia.konwledgebase.feignclient.KnowledgeQAFeignClient;
import cn.caijiajia.textengine.common.domain.Context;
import cn.caijiajia.textengine.core.manage.RedisManage;
import cn.caijiajia.textengine.knowledge.rule.context.enums.KnowledgeType;
import cn.caijiajia.textengine.knowledge.rule.context.enums.MessageType;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.KgTreeQA;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.MultiTerm;
import cn.caijiajia.textengine.knowledge.rule.context.knowledge.QA;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotKnowledgeMapPayload;
import cn.caijiajia.textengine.knowledge.rule.context.msg.BotTextPayload;
import cn.caijiajia.textengine.knowledge.rule.dto.ProcessResult;
import cn.caijiajia.textengine.knowledge.rule.dto.TreeNode;
import cn.caijiajia.textengine.knowledge.rule.handler.RouteHandler;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 知识导图交互路由处理器
 *
 * <p>处理 {@link KnowledgeType#T_KG_TREE_QA} 策略。</p>
 * <p>当知识召回匹配度高于阈值 B 且知识类型为 MINDMAP，
 * 或用户发送知识导图回复消息（USER_KNOWLEDGE_MAP_REPLY）时进入此模式，
 * 查询导图节点列表构建知识导图交互。</p>
 *
 * @author claude
 * @since 2026-04-08
 */
@Slf4j
@Component
public class KgTreeQARouteHandler implements RouteHandler<KgTreeQA> {

    @Autowired
    private RedisManage redisManage;

    @Resource
    private KnowledgeQAFeignClient knowledgeQAFeignClient;

    @Autowired
    private MultiTermRouteHandler multiTermRouteHandler;

    @Autowired
    private QARouteHandler qaRouteHandler;

    @Autowired
    private NoAnswerRouteHandler noAnswerRouteHandler;

    private static final String REDIS_KEY_PREFIX = "textengine:atlas:";
    private static final String ATLAS_QA_ID = "textengine:atlas:qaId:";

    @Override
    public KnowledgeType getStrategy() {
        return KnowledgeType.T_KG_TREE_QA;
    }

    @Override
    public ProcessResult<?> handle(Context context, KgTreeQA payload) {
        log.info("[KgTreeQARouteHandler] 查询知识导图交互, sessionId={}", context.getSessionId());
        TreeNode select = payload.getSelect();
        String rootId;
        MindMapNodeDTO currentNode = null;
        if (payload.isReentry()) {
            rootId = select.getRootId();
            String redisOpsValue = redisManage.getRedisOpsValue(REDIS_KEY_PREFIX + select.getRootId());
            if (StringUtils.isNotBlank(redisOpsValue)) {
                MindMapNodeDTO rootNode = JSON.parseObject(redisOpsValue, MindMapNodeDTO.class);
                currentNode = collectNodeAndDescendants(rootNode, select.getId());
            }
        } else {
            // 非重入，则解析命中的导图数据
            MindMapNodeDTO mindMapNodeDTO = JSON.parseObject(payload.getAtlasContent(), MindMapNodeDTO.class);
            rootId = mindMapNodeDTO.getBadouNodeId();
            // redis存入缓存
            redisManage.setRedisOpsValue(REDIS_KEY_PREFIX + rootId, payload.getAtlasContent(), 30, TimeUnit.MINUTES);
            redisManage.setRedisOpsValue(ATLAS_QA_ID + rootId, payload.getQaId(), 30, TimeUnit.MINUTES);
            currentNode = collectNodeAndDescendants(mindMapNodeDTO, select.getId());
        }
        return processKnowledgeMap(context, currentNode, rootId);
    }

    /**
     * 流程知识图谱
     *
     * @param context     上下文
     * @param currentNode 当前节点
     * @return {@link ProcessResult }
     */
    private ProcessResult<?> processKnowledgeMap(Context context, MindMapNodeDTO currentNode, String rootId) {
        if (Objects.isNull(currentNode)) {
            return noAnswerRouteHandler.noAnswerResult();
        }
        String type = currentNode.getType();
        String robotId = Optional.ofNullable(context.getExtendData().get("robotId")).map(Object::toString).orElse("default_channel");
        String qaId = redisManage.getRedisOpsValue(ATLAS_QA_ID + rootId);
        switch (type) {
            case "ROOT", "CATEGORY":
                List<MindMapNodeDTO> children = currentNode.getChildren();
                if (CollectionUtils.isNotEmpty(children)) {
                    List<BotKnowledgeMapPayload.Node> nodeList = children.stream()
                            .map(e -> {
                                String questionId = null;
                                String question = null;
                                String label = e.getTitle();
                                if ("JUMP".equals(e.getType())) {
                                    questionId = e.getJumpId();
                                    MindMapNodeDTO.Question standardQuestion = e.getStandardQuestion();
                                    if (Objects.nonNull(standardQuestion)) {
                                        question = standardQuestion.getQuestion();
                                        label = standardQuestion.getQuestion();
                                    }
                                }
                                return BotKnowledgeMapPayload.Node.builder()
                                        .id(e.getBadouNodeId())
                                        .label(label)
                                        // 子节点是jump节点，则展示questionId、question
                                        .questionId(questionId)
                                        .question(question)
                                        .rootId(rootId)
                                        .build();
                            })
                            .toList();
                    return ProcessResult.builder()
                            .answer(BotKnowledgeMapPayload.builder()
                                    .guideText(currentNode.getGuideScript())
                                    .options(nodeList)
                                    .build())
                            .answerType(MessageType.BOT_KNOWLEDGE_MAP.name())
                            .intentionType(KnowledgeType.T_KG_TREE_QA.name())
                            .intentionId(qaId)
                            .build();
                }
                break;
            // 意图节点，则获得相关机器人答案
            case "INTENT":
                List<MindMapNodeDTO.RobotAnswer> robotAnswers = currentNode.getRobotAnswers();
                if (CollectionUtils.isNotEmpty(robotAnswers)) {
                    MindMapNodeDTO.RobotAnswer robotAnswer = robotAnswers.stream()
                            .filter(e -> robotId.equals(e.getRobotId()))
                            .findFirst()
                            .orElse(robotAnswers.get(0));
                    return ProcessResult.builder()
                            .answer(BotTextPayload.builder()
                                    .content(robotAnswer.getAnswerContent())
                                    .build())
                            .answerType(MessageType.BOT_TEXT.name())
                            .intentionType(KnowledgeType.T_KG_TREE_QA.name())
                            .intentionId(qaId)
                            .build();
                }
                break;
            case "JUMP":
                // 根据jumpId 跳转到指定节点
                String jumpId = currentNode.getJumpId();
                QAChannel qaChannel = new QAChannel();
                qaChannel.setQaId(jumpId);
                qaChannel.setAnswerChannel(robotId);
                SingleDataResp<QAAnswerDom> qaAnswerDomSingleDataResp = knowledgeQAFeignClient.fetchQAAnswerAndSync(CommonReq.of(qaChannel));
                if (qaAnswerDomSingleDataResp != null && qaAnswerDomSingleDataResp.getData() != null) {
                    QAAnswerDom qaAnswerDom = qaAnswerDomSingleDataResp.getData();
                    KnowType knowType = qaAnswerDom.getType();
                    // 1)如果type是MULTI，则查知识库接口获取经营计划编号同步运行经营计划，返回facts。
                    if (KnowType.MULTI.equals(knowType)) {
                        // 执行多轮逻辑
                        MultiTerm multiTerm = MultiTerm.builder()
                                .qaId(qaAnswerDom.getQaId())
                                .userInput(currentNode.getStandardQuestion().getQuestion())
                                .flowKey(qaAnswerDom.getPlanId())
                                .reentry(false)
                                .build();
                        return multiTermRouteHandler.handle(context, multiTerm);
                    } else if (KnowType.QA.equals(knowType)) {
                        // 执行问答逻辑
                        return qaRouteHandler.handle(context, QA.builder()
                                .qaId(qaAnswerDom.getQaId())
                                .userInput(currentNode.getStandardQuestion().getQuestion())
                                .answer(Optional.ofNullable(qaAnswerDom.getAnswerHtml()).orElse(qaAnswerDom.getAnswer()))
                                .build());
                    }
                }
                break;
            default:
                break;
        }
        return noAnswerRouteHandler.noAnswerResult();
    }

    /**
     * 根据 badouNodeId 在树中查找并返回目标节点（BFS）
     *
     * <p>从根节点出发做广度优先遍历，定位 badouNodeId 匹配的节点并直接返回。
     * 返回的节点保留其原有的 children 结构，调用方可按需进一步遍历后代。</p>
     *
     * @param root        思维导图根节点
     * @param badouNodeId 目标节点的 badouNodeId
     * @return 匹配的目标节点；若未找到则返回 null
     */
    private MindMapNodeDTO collectNodeAndDescendants(MindMapNodeDTO root, String badouNodeId) {
        if (root == null || StringUtils.isBlank(badouNodeId)) {
            return null;
        }

        // BFS 定位目标节点
        Deque<MindMapNodeDTO> searchQueue = new ArrayDeque<>();
        searchQueue.add(root);
        while (!searchQueue.isEmpty()) {
            MindMapNodeDTO node = searchQueue.poll();
            if (badouNodeId.equals(node.getBadouNodeId())) {
                log.info("[KgTreeQARouteHandler] 找到 badouNodeId={} 对应的节点, title={}", badouNodeId, node.getTitle());
                return node;
            }
            if (node.getChildren() != null) {
                searchQueue.addAll(node.getChildren());
            }
        }

        log.warn("[KgTreeQARouteHandler] 未找到 badouNodeId={} 对应的节点", badouNodeId);
        return null;
    }
}
