package cn.caijiajia.textengine.service.robotmanage;

import cn.caijiajia.textengine.common.constants.Constants;
import cn.caijiajia.textengine.common.domain.IntentChatModelInfo;
import cn.caijiajia.textengine.common.domain.RobotRelationConfigInfo;
import cn.caijiajia.textengine.common.enums.RobotRelationModelType;
import cn.caijiajia.textengine.common.resp.inner.RobotPromptInfoResp;
import cn.caijiajia.textengine.common.resp.inner.RobotRelationResp;
import cn.caijiajia.textengine.repository.RobotRepository;
import cn.caijiajia.textengine.repository.pojo.TextEngineRobotModelRelation;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 机器人管理
 *
 * @author yaosongbing
 **/
@Slf4j
@Service
public class RobotManagerService {


    @Autowired
    private RobotRepository robotRepository;

    /**
     * 根据类型获取机器人与模型的关系列表
     *
     * @param relationType relationType
     * @param businessType businessType
     * @return 关系列表
     */
    public List<RobotRelationResp> getRobotRelation(String relationType, String businessType) {
        List<TextEngineRobotModelRelation> robotModelRelationByType = robotRepository.findRobotModelRelationByType(relationType, businessType);

        //先过滤系统默认的模型关系(系统默认的模型关系是不可以被业务编辑的)
        return Optional.ofNullable(robotModelRelationByType).orElse(Collections.emptyList()).stream()
                .filter(robotRelation -> NumberUtils.BYTE_ZERO.equals(robotRelation.getIsSystem()))
                .filter(robotRelation -> StringUtils.isNotBlank(robotRelation.getRelationData()))
                .map(robotRelation -> {
                    List<RobotRelationConfigInfo> robotRelationConfigInfos = JSON.parseArray(robotRelation.getRelationData(), RobotRelationConfigInfo.class);
                    if (CollectionUtils.isEmpty(robotRelationConfigInfos)) {
                        return null;
                    }
                    boolean isIntention = robotRelationConfigInfos.stream().anyMatch(robotRelationConf -> RobotRelationModelType.INTENT.name().equals(robotRelationConf.getModelType()));
                    return RobotRelationResp.builder()
                            .label(robotRelation.getRelationName())
                            .value(robotRelation.getRelationUuid())
                            .isIntention(isIntention ? Constants.Y : Constants.N)
                            .desc(robotRelation.getRemark())
                            .build();
                }).filter(Objects::nonNull).collect(Collectors.toList());

    }


    /**
     * 获取模型的提示词信息
     *
     * @param robotRelationUuid robotRelationUuid
     * @return 提示词信息
     */
    public RobotPromptInfoResp getRobotPromptInfo(String robotRelationUuid) {
        //先过滤系统默认的模型关系(系统默认的模型关系是不可以被业务编辑的)
        return Optional.ofNullable(robotRepository.findRobotModelRelationByUuid(robotRelationUuid))
                .filter(robotRelation -> NumberUtils.BYTE_ZERO.equals(robotRelation.getIsSystem()))
                .filter(robotRelation -> StringUtils.isNotBlank(robotRelation.getRelationData()))
                .map(robotRelation -> {
                    List<RobotRelationConfigInfo> robotRelationConfigInfos = JSON.parseArray(robotRelation.getRelationData(), RobotRelationConfigInfo.class);
                    if (CollectionUtils.isEmpty(robotRelationConfigInfos)) {
                        return null;
                    }

                    Map<String, RobotRelationConfigInfo> modelTypeMap = robotRelationConfigInfos.stream().collect(Collectors.toMap(RobotRelationConfigInfo::getModelType, Function.identity(), (o, n) -> n));

                    //开场白的角色模板
                    IntentChatModelInfo greetingConfModelInfo = Optional.ofNullable(modelTypeMap.get(RobotRelationModelType.GREETING.name()))
                            .map(RobotRelationConfigInfo::getIntentChatModelInfo).orElse(new IntentChatModelInfo());

                    //对话模板
                    IntentChatModelInfo dialogueConfModelInfo = Optional.ofNullable(modelTypeMap.get(RobotRelationModelType.DIALOGUE.name()))
                            .map(RobotRelationConfigInfo::getIntentChatModelInfo).orElse(new IntentChatModelInfo());

                    return RobotPromptInfoResp.builder()
                            .robotRelationUuid(robotRelation.getRelationUuid())
                            .occupation(StringUtils.defaultString(greetingConfModelInfo.getRoleOccupation()))
                            .personalityType(StringUtils.defaultString(dialogueConfModelInfo.getRolePersonality()))
                            .emotion(Optional.ofNullable(dialogueConfModelInfo.getEmotionRules()).orElse(Collections.emptyList())
                                    .stream().map(emotionRule -> RobotPromptInfoResp.Emotion.builder()
                                            .emotionType(StringUtils.defaultString(emotionRule.getEmotionType()))
                                            .emotionCode(StringUtils.defaultString(emotionRule.getEmotionType()))
                                            .emotionScene(StringUtils.defaultString(emotionRule.getEmotionScene()))
                                            .build()
                                    ).collect(Collectors.toList()))
                            .robotDialogueRule(RobotPromptInfoResp.RobotDialogueRule.builder()
                                    .hangup(StringUtils.defaultString(dialogueConfModelInfo.getHangupCondition()))
                                    .dialogueRule(StringUtils.defaultString(dialogueConfModelInfo.getDialogueStrategy()))
                                    .otherRule(StringUtils.defaultString(dialogueConfModelInfo.getOtherRules()))
                                    .build())
                            .aiRobotDialogueLimit(StringUtils.defaultString(dialogueConfModelInfo.getDialogueRestriction()))
                            .aiRobotSpecialScene(StringUtils.defaultString(dialogueConfModelInfo.getSpecialScenario()))
                            .build();
                })
                .orElse(null);

    }


}
