package cn.caijiajia.textengine.service;

import cn.caijiajia.textengine.acl.collectioncallservice.CollectionCallServiceAcl;
import cn.caijiajia.textengine.acl.req.collectioncallservice.GreetingGenerateReq;
import cn.caijiajia.textengine.acl.resp.collectioncallservice.GreetingGenerateResp;
import cn.caijiajia.textengine.common.constants.Constants;
import cn.caijiajia.textengine.common.domain.HistoryCommunication;
import cn.caijiajia.textengine.common.domain.RobotRelationConfigInfo;
import cn.caijiajia.textengine.common.enums.RobotRelationModelType;
import cn.caijiajia.textengine.common.req.api.GreetingReq;
import cn.caijiajia.textengine.common.resp.ResultResp;
import cn.caijiajia.textengine.common.resp.api.GreetingResp;
import cn.caijiajia.textengine.config.Configs;
import cn.caijiajia.textengine.config.configbean.CollectionCallServiceConfig;
import cn.caijiajia.textengine.enums.IntentionRobotScene;
import cn.caijiajia.textengine.repository.pojo.TextEngineMessage;
import cn.caijiajia.textengine.service.executor.IntentionRobotExecutor;
import cn.caijiajia.textengine.util.ChatParserUtil;
import cn.caijiajia.textengine.util.ExpUtil;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 开场白服务类
 *
 * @author yaosongbing
 **/
@Service
@Slf4j
public class GreetingService {

    @Resource
    private CollectionCallServiceAcl collectionCallServiceAcl;

    @Resource
    private IntentionRobotExecutor intentionRobotExecutor;

    @Resource
    private MessageService messageService;


    @Resource
    private CacheService cacheService;

    @Resource
    private Configs configs;


    /**
     * 生成开场白
     * {{emotion=neutral}}
     *
     * @param req req
     * @return ResultResp<GreetingResp>
     */
    public ResultResp<GreetingResp> generate(GreetingReq req) {

        //查询开场白模型配置
        RobotRelationConfigInfo robotModelConfigCache = cacheService.getRobotModelConfigCache(req.getLlmId(), RobotRelationModelType.GREETING.name());

        if (Objects.isNull(robotModelConfigCache)) {
            CollectionCallServiceConfig.CollectionCallServiceUrl collectionCallServiceUrl = configs.getCollectionCallServiceConfig().getRobotModelMap()
                    .getOrDefault(req.getLlmId(), null);

            robotModelConfigCache = Optional.ofNullable(collectionCallServiceUrl).map(collectionCallServiceConf -> RobotRelationConfigInfo.builder()
                            .relationUuid(req.getLlmId())
                            .isSystem(Boolean.TRUE)
                            .modelUrl(collectionCallServiceUrl.getGenerateGreeting())
                            .build())
                    .orElse(null);

        }

        if (Objects.isNull(robotModelConfigCache)) {
            log.error("[GreetingService][generate] 机器人与开场白模型的关系配置不存在  robotRelationId = {}", req.getLlmId());
            throw ExpUtil.of(500, "机器人与开场白模型的关系配置不存在").unchecked();
        }

        List<HistoryCommunication> historyCommunicationList = new ArrayList<>();
        if (StringUtils.isNotBlank(req.getHistoryCommunication())) {
            historyCommunicationList = JSON.parseArray(req.getHistoryCommunication(), HistoryCommunication.class);
        }
        //解析参数
        GreetingGenerateReq greetingGenerateReq = GreetingGenerateReq.builder()
                .scene(Optional.ofNullable(IntentionRobotScene.of(req.getScene()))
                        .map(IntentionRobotScene::getDesc).orElse(StringUtils.EMPTY))
                .queue(req.getQueue())
                .historyCommunication(intentionRobotExecutor.buildHistoryCommunicationString(historyCommunicationList))
                .customerInformation(JSON.parseObject(ChatParserUtil.escapeControlCharsInJsonStrings(req.getCustomerInformation())))
                .isApi(StringUtils.equals("Y", req.getIsApi()))
                .build();

        //不是系统默认模型。传入业务配置的提示词
        if (!robotModelConfigCache.getIsSystem()) {
            greetingGenerateReq.setRoleOccupation(req.getOccupation());
        }

        //调用模型
        GreetingGenerateResp greetingGenerateResp = collectionCallServiceAcl.generateGreeting(greetingGenerateReq, robotModelConfigCache);

        if (Objects.isNull(greetingGenerateResp)) {
            throw ExpUtil.of(500, "模型未返回开场白").unchecked();
        }

        //开场白内容
        String content = greetingGenerateResp.getResponse();

        if (StringUtils.isBlank(content)) {
            throw ExpUtil.of(500, "模型未返回开场白").unchecked();
        }

        //有情绪
        if (StringUtils.isNotBlank(greetingGenerateResp.getEmotion())) {
            content = String.format(Constants.ROBOT_EMOTION_CONTENT_TPL,
                    greetingGenerateResp.getEmotion(),
                    greetingGenerateResp.getResponse());
        }


        TextEngineMessage textEngineMessage = TextEngineMessage.builder()
                .greetingUuid(req.getGreetingUid())
                .robotUuid(StringUtils.EMPTY)
                .relationUuid(req.getLlmId())
                .sessionId(StringUtils.EMPTY)
                .messageId(StringUtils.EMPTY)
                .uid(req.getUid())
                .robotChatUuid(StringUtils.EMPTY)
                .robotContent(content)
                .userContent(StringUtils.EMPTY)
                .modelContent(greetingGenerateResp.getResponse())
                .emotion(StringUtils.defaultString(greetingGenerateResp.getEmotion()))
                .intention(StringUtils.defaultString(greetingGenerateResp.getIntent()))
                .accessorCode(Constants.SHU_HE_GREETING)
                .build();

        messageService.saveGreetingMessage(textEngineMessage);

        //返回参数
        return ResultResp.success(GreetingResp.builder()
                .content(content)
                .build());
    }




}
