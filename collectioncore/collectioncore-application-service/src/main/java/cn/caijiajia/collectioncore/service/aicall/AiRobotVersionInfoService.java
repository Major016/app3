package cn.caijiajia.collectioncore.service.aicall;

import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotVersionPromptInfoResp;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Objects;
import java.util.Optional;

/**
 * AiRobotVersionInfoService
 *
 * @author yaosongbing
 **/
@Slf4j
@Service
public class AiRobotVersionInfoService {

    private static final String OPENING_SPEECH_CODE = "openingSpeech";


    private static final String DIALOGUE_PROCESS_CODE = "dialogueProcess";


    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    /**
     * 根据版本信息ID查询提示词信息
     *
     * @param id 版本信息主键ID
     * @return 提示词信息
     */
    public ResultDto<AiRobotVersionPromptInfoResp> queryPromptInfoById(Long id) {
        if (Objects.isNull(id)) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "版本信息ID不能为空");
        }

        Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
        condition.and().andEqual(AiRobotVersionInfo::getId, id);
        AiRobotVersionInfo versionInfo = aiRobotVersionInfoMapper.findOne(condition);

        if (Objects.isNull(versionInfo)) {
            return ResultDto.fail(ResultDto.CODE_FAIL, "机器人版本信息不存在");
        }

        Optional<UserPromptInfo> userPromptInfoOpt = Optional.ofNullable(JSON.parseObject(versionInfo.getUserPromptInfo(), UserPromptInfo.class));
        Optional<SystemPromptInfo> systemPromptInfoOpt = Optional.ofNullable(JSON.parseObject(versionInfo.getSystemPromptInfo(), SystemPromptInfo.class));

        AiRobotVersionPromptInfoResp resp = AiRobotVersionPromptInfoResp.builder()
                .id(versionInfo.getId())
                .openingSpeech(buildOpeningSpeech(userPromptInfoOpt, systemPromptInfoOpt))
                .dialogueProcess(buildDialogueProcess(userPromptInfoOpt, systemPromptInfoOpt))
                .build();
        return ResultDto.success(resp);
    }


    /**
     * 开场白
     *
     * @param userPromptInfoOpt   用户提示词
     * @param systemPromptInfoOpt 系统提示词
     * @return 开场白提示词
     */
    private AiRobotVersionPromptInfoResp.PromptScene buildOpeningSpeech(Optional<UserPromptInfo> userPromptInfoOpt,
                                                                        Optional<SystemPromptInfo> systemPromptInfoOpt) {
        return AiRobotVersionPromptInfoResp.PromptScene.builder()
                .sceneCode(OPENING_SPEECH_CODE)
                .userPromptInfo(userPromptInfoOpt.map(UserPromptInfo::getOpeningSpeech).orElse(StringUtils.EMPTY))
                .systemPromptInfo(systemPromptInfoOpt.map(SystemPromptInfo::getOpeningSpeech).orElse(StringUtils.EMPTY))
                .build();
    }


    /**
     * 对话流程
     *
     * @param userPromptInfoOpt   用户提示词
     * @param systemPromptInfoOpt 系统提示词
     * @return 对话流程提示词
     */
    private AiRobotVersionPromptInfoResp.PromptScene buildDialogueProcess(Optional<UserPromptInfo> userPromptInfoOpt,
                                                                          Optional<SystemPromptInfo> systemPromptInfoOpt) {
        return AiRobotVersionPromptInfoResp.PromptScene.builder()
                .sceneCode(DIALOGUE_PROCESS_CODE)
                .userPromptInfo(userPromptInfoOpt.map(UserPromptInfo::getDialogueProcess).orElse(StringUtils.EMPTY))
                .systemPromptInfo(systemPromptInfoOpt.map(SystemPromptInfo::getProcessPrompt).orElse(StringUtils.EMPTY))
                .stageFlag(systemPromptInfoOpt.map(SystemPromptInfo::getStageFlag).orElse(StringUtils.EMPTY))
                .stageConf(systemPromptInfoOpt.map(SystemPromptInfo::getStageConf).orElse(Collections.emptyList()))
                .build();
    }
}
