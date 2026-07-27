package cn.caijiajia.collectioncore.common.req.deepspeaker;

import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;

import java.util.List;
/**
 * AI机器人配置接口
 * 用于统一处理 Create 和 Update 请求中的配置字段
 *
 * @author guorenjie
 */
public interface AiRobotConfigurable {

    // 角色特点相关
    String getPersonalityType();
    void setPersonalityType(String personalityType);

    String getSocialIdentity();
    void setSocialIdentity(String socialIdentity);

    String getUserProfile();
    void setUserProfile(String userProfile);

    // 对话流程相关
    String getAiRobotDialogueProcess();
    void setAiRobotDialogueProcess(String aiRobotDialogueProcess);

    // 对话步骤
    List<AiRobotDialogueStep> getAiRobotDialogueStepList();
    void setAiRobotDialogueStepList(List<AiRobotDialogueStep> aiRobotDialogueStep);

    // 完整的角色特点 JSON
    String getAiRobotCharacter();
    void setAiRobotCharacter(String aiRobotCharacter);

    // 情绪
    List<Emotion> getEmotion();
    void setEmotion(List<Emotion> emotion);

    // 职业
    String getOccupation();
    void setOccupation(String occupation);

    // 对话规则
    RobotDialogueRule getRobotDialogueRule();
    void setRobotDialogueRule(RobotDialogueRule robotDialogueRule);
}