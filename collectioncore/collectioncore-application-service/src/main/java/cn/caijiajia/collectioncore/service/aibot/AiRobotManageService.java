package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.aibotengine.common.bo.AiRobotBusinessConfig;
import cn.caijiajia.aibotengine.common.bo.BusinessOption;
import cn.caijiajia.aibotengine.common.bo.TimbreConfig;
import cn.caijiajia.aibotengine.common.enums.AuthCodeRoleEnum;
import cn.caijiajia.aibotengine.common.resp.deepspeaker.AiTaskAuthCodeResp;
import cn.caijiajia.aibotengine.feignclient.AiBotFeignClient;
import cn.caijiajia.aibotengine.feignclient.AiTaskFeignClient;
import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.aibot.SystemPromptInfo;
import cn.caijiajia.collectioncore.common.req.aibot.UserPromptInfo;
import cn.caijiajia.collectioncore.common.req.deepspeaker.*;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.*;
import cn.caijiajia.collectioncore.common.utils.PageBean;
import cn.caijiajia.collectioncore.common.vo.AiRobotSimpleVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.AiRobotChannelVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.BottomTagVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.CommonQuestionVo;
import cn.caijiajia.collectioncore.common.vo.airobot.text.KnowledgeCategoryItemVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.domain.bo.AiTaskRecordStatusChangeBo;
import cn.caijiajia.collectioncore.domain.enums.TenantEnum;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotSceneEnum;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotStatus;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotVersionStatus;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiTaskDetailEnum;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiTaskStatusEnum;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateParamsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.*;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.AiTimbreInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.producer.AiBotProducer;
import cn.caijiajia.collectioncore.service.auth.AibotAuthService;
import cn.caijiajia.collectioncore.util.DateUtil;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.dict.starter.annotations.Dict;
import cn.caijiajia.dict.starter.entity.DictItem;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.google.common.collect.Maps;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.curator.shaded.com.google.common.collect.Lists;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.common.resp.ResultDto.CODE_FAIL;

/**
 * 文件名：AiRobotManageService
 * 创建日期：2025/10/16
 * 作者：guorenjie
 */
@Service
@Slf4j
public class AiRobotManageService {

    @Autowired
    private AiRobotCommonService aiRobotCommonService;

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;

    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    @Autowired
    private AiTimbreInfoMapper aiTimbreInfoMapper;

    @Autowired
    private AiTaskInfoMapper aiTaskInfoMapper;

    @Autowired
    private AiTaskManagerService aiTaskManagerService;

    @Autowired
    private AiTaskFeignClient aiTaskFeignClient;

    @Autowired
    private AiBotFeignClient aiBotFeignClient;

    @Autowired
    private DataAuthorizationApiFeignClient dataAuthorizationApiFeignClient;

    @Autowired
    private AibotAuthService authService;

    @Resource
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private AiTaskRecordMapper aiTaskRecordMapper;

    @Autowired
    private AiBotProducer aiBotProducer;

    @Autowired
    private AibotTaskTestReportMapper aibotTaskTestReportMapper;

    @Dict(code = "AI_ROBOT_CHANNEL")
    @Getter
    private LinkedHashMap<String, DictItem> aiRobotChannels;

    @Resource
    private AiCallTemplateParamsMapper aiCallTemplateParamsMapper;

    /**
     * 预处理
     *
     * @param req
     */
    private void preprocess(AiRobotConfigurable req, String tenant, String businessType) {
        if (req == null) {
            return;
        }

        // 前端处理头像, 测试时处理机械人角色对话配置
        //parseUserProfile(req);
        handleAiRobotConfig(req, tenant, businessType);
    }

    /**
     * 随机生成AI机器人配置（通用版本）
     * 支持 Create 和 Update 请求
     *
     * @param configurable 实现了 AiRobotConfigurable 接口的请求对象，不能为null
     */
    private void handleAiRobotConfig(AiRobotConfigurable configurable, String tenant, String businessType) {
        // 参数校验
        if (configurable == null) {
            log.warn("请求对象不能为null");
            return;
        }

        try {
            JSONObject aiRobotCharacterJsonObject = new JSONObject();
            if (StringUtils.isNotEmpty(configurable.getPersonalityType())) {
                aiRobotCharacterJsonObject.put("personalityType", configurable.getPersonalityType());
            }
            if (StringUtils.isNotEmpty(configurable.getSocialIdentity())) {
                aiRobotCharacterJsonObject.put("socialIdentity", configurable.getSocialIdentity());
            }
            if (StringUtils.isNotEmpty(configurable.getUserProfile())) {
                aiRobotCharacterJsonObject.put("userProfile", configurable.getUserProfile());
            }
            if (!aiRobotCharacterJsonObject.isEmpty()) {
                String aiRobotCharacterJsonString = aiRobotCharacterJsonObject.toJSONString();
                configurable.setAiRobotCharacter(aiRobotCharacterJsonString);
            } else {
                configurable.setAiRobotCharacter("");
            }
        } catch (Exception e) {
            log.debug(e.getMessage());
        }
    }

    /**
     * AI外呼机器人配置预处理
     * 支持 Create 和 Update 请求
     *
     * @param configurable 实现了 AiRobotConfigurable 接口的请求对象，不能为null
     */
    public void handleRobotConfig(AiRobotManageCreateReq configurable) {
        // 参数校验
        if (configurable == null) {
            log.warn("请求对象不能为null");
            return;
        }

        try {
            JSONObject aiRobotCharacterJsonObject = new JSONObject();
            if (StringUtils.isNotEmpty(configurable.getPersonalityType())) {
                // 性格
                aiRobotCharacterJsonObject.put("personalityType", configurable.getPersonalityType());
            }
            if (StringUtils.isNotEmpty(configurable.getOccupation())) {
                // 职业
                aiRobotCharacterJsonObject.put("occupation", configurable.getOccupation());
            }
            if (CollectionUtils.isNotEmpty(configurable.getEmotion())) {
                // 情绪
                aiRobotCharacterJsonObject.put("emotion", configurable.getEmotion());
            }
            if (!aiRobotCharacterJsonObject.isEmpty()) {
                // 角色特点
                String aiRobotCharacterJsonString = aiRobotCharacterJsonObject.toJSONString();
                configurable.setAiRobotCharacter(aiRobotCharacterJsonString);
            } else {
                configurable.setAiRobotCharacter("");
            }
        } catch (Exception e) {
            log.debug(e.getMessage());
        }
    }

    /**
     * AI外呼机器人配置预处理
     * 支持 Create 和 Update 请求
     *
     * @param configurable 实现了 AiRobotConfigurable 接口的请求对象，不能为null
     */
    public void handleUpdateRobotConfig(AiRobotManageUpdateReq configurable) {
        // 参数校验
        if (configurable == null) {
            log.warn("请求对象不能为null");
            return;
        }

        try {
            JSONObject aiRobotCharacterJsonObject = new JSONObject();
            if (StringUtils.isNotEmpty(configurable.getPersonalityType())) {
                // 性格
                aiRobotCharacterJsonObject.put("personalityType", configurable.getPersonalityType());
            }
            if (StringUtils.isNotEmpty(configurable.getOccupation())) {
                // 职业
                aiRobotCharacterJsonObject.put("occupation", configurable.getOccupation());
            }
            if (CollectionUtils.isNotEmpty(configurable.getEmotion())) {
                // 情绪
                aiRobotCharacterJsonObject.put("emotion", configurable.getEmotion());
            }
            if (!aiRobotCharacterJsonObject.isEmpty()) {
                // 角色特点
                String aiRobotCharacterJsonString = aiRobotCharacterJsonObject.toJSONString();
                configurable.setAiRobotCharacter(aiRobotCharacterJsonString);
            } else {
                configurable.setAiRobotCharacter("");
            }
        } catch (Exception e) {
            log.debug(e.getMessage());
        }
    }

    /**
     * 从 JSON 字符串解析对话流程，转换为 AiRobotDialogueStep 对象列表
     *
     * @param configurable 配置对象
     * @return 对话步骤列表，如果解析失败或数据为空则返回空列表（不返回 null）
     */
    public void parseDialogueProcess(AiRobotConfigurable configurable) {
        String dialogueProcessJson = configurable.getAiRobotDialogueProcess();
        // 安全检查：避免 NPE 和空字符串
        if (StringUtils.isEmpty(dialogueProcessJson)) {
            log.debug("对话流程 JSON 为空，返回空列表");
            return;
        }

        try {
            // 解析 JSON 数组
            List<AiRobotDialogueStep> dialogueStepList = JSON.parseArray(
                    dialogueProcessJson,
                    AiRobotDialogueStep.class);

            // 安全检查：确保解析成功且不为空
            if (dialogueStepList == null || dialogueStepList.isEmpty()) {
                log.debug("解析后的对话流程列表为空");
                return;
            }
            configurable.setAiRobotDialogueStepList(dialogueStepList);
        } catch (Exception e) {
            // 处理 JSON 解析异常，记录日志并返回空列表（而非抛出异常）
            log.warn("解析对话流程 JSON 失败，JSON 内容: {}", dialogueProcessJson, e);
        }
    }

    /**
     * 从 JSON 字符串解析对话流程，转换为 AiRobotDialogueStep 对象列表
     *
     * @param configurable 配置对象
     * @return 对话步骤列表，如果解析失败或数据为空则返回空列表（不返回 null）
     */
    public void parseCharacter(AiRobotConfigurable configurable) {
        String aiRobotCharacter = configurable.getAiRobotCharacter();

        // 安全检查：避免 NPE 和空字符串
        if (StringUtils.isEmpty(aiRobotCharacter)) {
            return;
        }

        try {
            // 解析 JSON 字符串
            JSONObject aiRobotCharacterJson = JSONObject.parseObject(aiRobotCharacter);

            // 安全检查：确保解析成功
            if (aiRobotCharacterJson == null) {
                return;
            }

            configurable.setAiRobotCharacter(aiRobotCharacter);

            // 提取 personalityType
            String personalityType = aiRobotCharacterJson.getString("personalityType");
            if (StringUtils.isNotEmpty(personalityType)) {
                configurable.setPersonalityType(personalityType);
            }

            // 提取 socialIdentity
            String socialIdentity = aiRobotCharacterJson.getString("socialIdentity");
            if (StringUtils.isNotEmpty(socialIdentity)) {
                configurable.setSocialIdentity(socialIdentity);
            }

            // 提取 userProfile（嵌套的 JSON 对象）
            String userProfile = aiRobotCharacterJson.getString("userProfile");
            if (StringUtils.isNotEmpty(userProfile)) {
                configurable.setUserProfile(userProfile);
            }
        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "解析 aiRobotCharacter JSON 失败");
        }
    }

    /**
     * 从 JSON 字符串解析对话流程，转换为 AiRobotDialogueStep 对象列表
     *
     * @param configurable 配置对象
     * @return 对话步骤列表，如果解析失败或数据为空则返回空列表（不返回 null）
     */
    public void parseCallCharacter(AiRobotManageResp configurable) {
        String aiRobotCharacter = configurable.getAiRobotCharacter();

        // 安全检查：避免 NPE 和空字符串
        if (StringUtils.isEmpty(aiRobotCharacter)) {
            return;
        }

        try {
            // 解析 JSON 字符串
            JSONObject aiRobotCharacterJson = JSONObject.parseObject(aiRobotCharacter);

            // 安全检查：确保解析成功
            if (aiRobotCharacterJson == null) {
                return;
            }

            // 提取性格personalityType
            String personalityType = aiRobotCharacterJson.getString("personalityType");
            if (StringUtils.isNotEmpty(personalityType)) {
                configurable.setPersonalityType(personalityType);
            }

            // 提取职业occupation
            String occupation = aiRobotCharacterJson.getString("occupation");
            if (StringUtils.isNotEmpty(occupation)) {
                configurable.setOccupation(occupation);
            }

            // 提取情绪 emotion（嵌套的 JSON 对象）
            String emotion = aiRobotCharacterJson.getString("emotion");
            if (StringUtils.isNotEmpty(emotion)) {
                configurable.setEmotion(JSON.parseArray(emotion, Emotion.class));
            }

            // 提取机器人对话规则 robotDialogueRule
            String  robotDialogueRule = configurable.getAiRobotDialogueProcess();
            configurable.setRobotDialogueRule(JSON.parseObject(robotDialogueRule, RobotDialogueRule.class));

            /**
             * 用户提示词：DB 中存储为 JSON 字符串，解析后序列化回 String
             */
            String userPromptInfoStr = configurable.getUserPromptInfo();
            if (StringUtils.isNotEmpty(userPromptInfoStr)) {
                UserPromptInfo userPromptInfo = JSON.parseObject(userPromptInfoStr, UserPromptInfo.class);
                configurable.setUserPromptInfo(JSON.toJSONString(userPromptInfo));
            }

            /**
             * 系统提示词：DB 中存储为 JSON 字符串，解析后序列化回 String
             */
            String systemPromptInfoStr = configurable.getSystemPromptInfo();
            if (StringUtils.isNotEmpty(systemPromptInfoStr)) {
                SystemPromptInfo systemPromptInfo = JSON.parseObject(systemPromptInfoStr, SystemPromptInfo.class);
                configurable.setSystemPromptInfo(JSON.toJSONString(systemPromptInfo));
            }

        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "解析 aiRobotCharacter JSON 失败");
        }
    }

    /**
     * 从 JSON 字符串解析外呼角色特点（AiRobotManageVersionInfoResp 重载）
     *
     * @param configurable 版本详情响应对象
     */
    public void parseCallCharacter(AiRobotManageVersionInfoResp configurable) {
        String aiRobotCharacter = configurable.getAiRobotCharacter();

        // 安全检查：避免 NPE 和空字符串
        if (StringUtils.isEmpty(aiRobotCharacter)) {
            return;
        }

        try {
            // 解析 JSON 字符串
            JSONObject aiRobotCharacterJson = JSONObject.parseObject(aiRobotCharacter);

            // 安全检查：确保解析成功
            if (aiRobotCharacterJson == null) {
                return;
            }

            // 提取性格personalityType
            String personalityType = aiRobotCharacterJson.getString("personalityType");
            if (StringUtils.isNotEmpty(personalityType)) {
                configurable.setPersonalityType(personalityType);
            }

            // 提取职业occupation
            String occupation = aiRobotCharacterJson.getString("occupation");
            if (StringUtils.isNotEmpty(occupation)) {
                configurable.setOccupation(occupation);
            }

            // 提取情绪 emotion（嵌套的 JSON 对象）
            String emotion = aiRobotCharacterJson.getString("emotion");
            if (StringUtils.isNotEmpty(emotion)) {
                configurable.setEmotion(JSON.parseArray(emotion, Emotion.class));
            }

            // 提取机器人对话规则 robotDialogueRule
            String robotDialogueRule = configurable.getAiRobotDialogueProcess();
            configurable.setRobotDialogueRule(JSON.parseObject(robotDialogueRule, RobotDialogueRule.class));

            /**
             * 用户提示词：DB 中存储为 JSON 字符串，解析后序列化回 String
             */
            String userPromptInfoStr = configurable.getUserPromptInfo();
            if (StringUtils.isNotEmpty(userPromptInfoStr)) {
                UserPromptInfo userPromptInfo = JSON.parseObject(userPromptInfoStr, UserPromptInfo.class);
                configurable.setUserPromptInfo(JSON.toJSONString(userPromptInfo));
            }

            /**
             * 系统提示词：DB 中存储为 JSON 字符串，解析后序列化回 String
             */
            String systemPromptInfoStr = configurable.getSystemPromptInfo();
            if (StringUtils.isNotEmpty(systemPromptInfoStr)) {
                SystemPromptInfo systemPromptInfo = JSON.parseObject(systemPromptInfoStr, SystemPromptInfo.class);
                configurable.setSystemPromptInfo(JSON.toJSONString(systemPromptInfo));
            }

        } catch (Exception e) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "解析 aiRobotCharacter JSON 失败");
        }
    }

    /**
     * 新建机器人
     *
     * @param req 新建机器人请求
     * @return ResultDto<String>
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public ResultDto<AiRobotSimpleVo> createRobot(AiRobotManageCreateReq req) {
        //校验
        if (req == null || StringUtils.isEmpty(req.getName())
                || StringUtils.isEmpty(req.getTenant())
                || (StringUtils.isEmpty(req.getBusinessType()) && req.getScene() != 3)
                || (StringUtils.isEmpty(req.getTimbreKey()) && req.getScene() != 3)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        //机器人唯一性校验
        int checked = aiRobotBaseInfoMapper.countByName(req.getName());
        if (checked > 0) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "名字不能重复");
        }
        // 创建人
        String operator = ParameterThreadLocal.getName();
        String uid = ParameterThreadLocal.getUid();
        // 机器人id
        String aiRobotId = UUID.randomUUID().toString();

        // 校验req.getUserData()的参数是否在模板参数中配置了
        if (CollectionUtils.isNotEmpty(req.getUserData())) {
            List<AiCallTemplateParams> templateParamsList = queryUserTemplatePara();
            if (CollectionUtils.isNotEmpty(templateParamsList)) {
                Set<String> configuredParamKeys = templateParamsList.stream()
                        .map(AiCallTemplateParams::getParamKey)
                        .collect(Collectors.toSet());
                List<String> unconfiguredParams = req.getUserData().stream()
                        .filter(param -> !configuredParamKeys.contains(param))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(unconfiguredParams)) {
                    throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE,
                            String.join("、", unconfiguredParams) + "未配置");
                }
            } else {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE,
                        String.join("、", req.getUserData()) + "未配置");
            }
        }

        if (req.getScene() == 1) {
            preprocess(req, req.getTenant(), req.getBusinessType());
        } else if (req.getScene() == 3) {
            channelCheck(req.getTenant(), req.getChannels(), null);
        } else {
            // 新增AI外呼机器人角色特点逻辑处理
            handleRobotConfig(req);
        }

        // 机器人baseInfo
        AiRobotBaseInfo baseInfo = AiRobotBaseInfo.builder()
                .tenant(req.getTenant())
                .name(req.getName())
                .aiRobotId(aiRobotId)
                .icon(req.getIcon())
                .businessType(req.getBusinessType())
                .scene(req.getScene())
                .creatorName(operator)
                .dataFlag(1)
                .updatedBy(uid)
                .createdBy(uid)
                .build();

        String aiRobotDialogueProcess;
        if (baseInfo.getScene() == 1) {
            aiRobotDialogueProcess = req.getAiRobotDialogueProcess() == null ? "" : req.getAiRobotDialogueProcess();
        } else if (req.getScene() == 3) {
            // 客服文本机器人场景：保存业务渠道关联
            aiRobotDialogueProcess = "";
            baseInfo.setChannels(req.getChannels() == null ? "" : JSON.toJSONString(req.getChannels()));
        } else {
            aiRobotDialogueProcess = req.getRobotDialogueRule() == null ? "" : JSON.toJSONString(req.getRobotDialogueRule());
        }

        UserPromptInfo userPromptInfo = null;
        if(req.getUserPromptInfo() != null){
            userPromptInfo = req.getUserPromptInfo();
            userPromptInfo.setUserData(req.getUserData());
        }

        // 版本
        AiRobotVersionInfo versionInfo = AiRobotVersionInfo.builder()
                .version(1) //版本由1开始
                .tenant(req.getTenant())
                .aiRobotId(aiRobotId)
                .aiRobotTimbreKey(req.getTimbreKey())
                .businessType(req.getBusinessType())
                .status(AiRobotVersionStatus.INIT.getCode())
                .description(req.getDescription() == null ? "" : req.getDescription())
                .onlineDescription("")
                .aiRobotCharacter(req.getAiRobotCharacter() == null ? "" : req.getAiRobotCharacter())
                .aiRobotDialogueProcess(aiRobotDialogueProcess)
                // 增加外呼机器人参数 begin
                .agentId(req.getAgentId() == null ? "" : req.getAgentId())
                .aiRobotDialogueLimit(req.getAiRobotDialogueLimit() == null ? "" : req.getAiRobotDialogueLimit())
                .aiRobotSpecialScene(req.getAiRobotSpecialScene() == null ? "" : req.getAiRobotSpecialScene())
                .llmId(req.getLlmId() == null ? "" : req.getLlmId())
                .platform(req.getPlatform() == null ? "" : req.getPlatform())
                .summaryId(req.getSummaryId() == null ? "" : req.getSummaryId())
                .userData(req.getUserData() == null ? "" : JSONObject.toJSONString(req.getUserData()))
                .userPromptInfo(userPromptInfo == null ? "" :JSONObject.toJSONString(userPromptInfo))
                .systemPromptInfo(req.getSystemPromptInfo() == null ? "" : JSONObject.toJSONString(req.getSystemPromptInfo()))
                // 增加外呼机器人参数 end
                .createdBy(uid)
                .updatedBy(uid)
                .updaterName(operator)
                .build();
        // 客服文本机器人场景：保存底部标签/知识分类到版本快照，常见问题从配置中心读取
        if (baseInfo.getScene() != null && baseInfo.getScene() == 3) {
            versionInfo.setBottomTags(req.getBottomTags() == null ? "" : JSON.toJSONString(req.getBottomTags()));
            versionInfo.setKnowledgeCategories(req.getKnowledgeCategories() == null ? "" : JSON.toJSONString(req.getKnowledgeCategories()));
        }
        //从配置文件中获取音色提供商
        if (req.getScene() != 3 && aiBotFeignClient.getTimbreConfigMap() != null && MapUtils.isNotEmpty(aiBotFeignClient.getTimbreConfigMap().getData())) {
            Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap().getData();
            TimbreConfig characterConfig = timbreConfigMap.get(req.getTimbreKey());
            if (characterConfig != null) {
                versionInfo.setAiRobotTimbreServiceProvider(characterConfig.getTimbreServiceProvider());
            }
        }

        aiRobotBaseInfoMapper.insertAiRobotBaseInfo(baseInfo);
        aiRobotVersionInfoMapper.save(versionInfo);
        //为创建者自动授予拥有者权限
        authService.createAuth(aiRobotId, req.getName());
        authService.createNodeResource(req.getTenant(), aiRobotId, req.getName());

        AiRobotSimpleVo aiRobotSimpleVo = AiRobotSimpleVo.builder()
                .aiRobotId(baseInfo.getAiRobotId())
                .name(baseInfo.getName())
                .version(versionInfo.getVersion())
                .robotVersionId(versionInfo.getId())// 外呼场景新增
                .build();

        return ResultDto.success(aiRobotSimpleVo);
    }

    /**
     * 渠道唯一性校验（相同租户的文本机器人下渠道不能重复，只能设置关联一个机器人）
     *
     * @param tenant          租户标识
     * @param channelCodes    待校验的渠道编码列表
     * @param excludeRobotId  需排除的机器人ID（更新场景排除自身，创建场景传null）
     */
    private void channelCheck(String tenant, List<String> channelCodes, String excludeRobotId) {
        if (CollectionUtils.isEmpty(channelCodes)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "渠道不能为空");
        }
        List<AiRobotBaseInfo> existingRobots = aiRobotBaseInfoMapper.selectByTenantAndScene(tenant, 3);
        if (CollectionUtils.isEmpty(existingRobots)) {
            return;
        }
        for (AiRobotBaseInfo existingRobot : existingRobots) {
            if (StringUtils.isNotEmpty(excludeRobotId) && excludeRobotId.equals(existingRobot.getAiRobotId())) {
                continue;
            }
            if (StringUtils.isEmpty(existingRobot.getChannels())) {
                continue;
            }
            List<String> existingChannels = JSON.parseArray(existingRobot.getChannels(), String.class);
            if (CollectionUtils.isNotEmpty(existingChannels)) {
                for (String channelCode : channelCodes) {
                    if (existingChannels.contains(channelCode)) {
                        throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "渠道 " + channelCode + " 已被其他机器人(" + existingRobot.getName() + ")关联，不能重复");
                    }
                }
            }
        }
    }

    /**
     * update机器人
     *
     * @param req 更新请求
     * @return 结果 DTO
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public ResultDto<AiRobotSimpleVo> updateRobot(AiRobotManageUpdateReq req) {
        //check update robot exist
        Condition<AiRobotBaseInfo> robotBaseInfoCondition = new Condition<>(AiRobotBaseInfo.class);
        robotBaseInfoCondition.and().andEqual(AiRobotBaseInfo::getAiRobotId, req.getAiRobotId());
        Hints<AiRobotBaseInfo> hints = new Hints<>();
        hints.appendSelectPropertyNames(AiRobotBaseInfo::getAiRobotId);
        List<AiRobotBaseInfo> robotBaseInfos = aiRobotBaseInfoMapper.findAllByConditionHints(robotBaseInfoCondition, hints);
        if (CollectionUtils.isEmpty(robotBaseInfos) || robotBaseInfos.get(0) == null) {
            return ResultDto.fail(CODE_FAIL, "机器人不存在");
        }
        AiRobotVersionInfo aiRobotVersionInfo;
        if (req.getVersion() != null) {
            Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
            condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, req.getAiRobotId())
                    .andEqual(AiRobotVersionInfo::getVersion, req.getVersion()).andEqual(AiRobotVersionInfo::getIsDeleted, 0);
            aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(condition);
            if (aiRobotVersionInfo == null ) {
                return ResultDto.fail(CODE_FAIL, "机器人状态异常");
            }
            if (!Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.INIT.getCode())) {
                return ResultDto.fail(CODE_FAIL, "机器人版本状态异常");
            }
        } else {
            // 查询当前最大版本
            aiRobotVersionInfo = aiRobotVersionInfoMapper.selectLatestVersionByAiRobotId(req.getAiRobotId());
        }
        // 校验req.getUserData()的参数是否在模板参数中配置了
        if (CollectionUtils.isNotEmpty(req.getUserData())) {
            List<AiCallTemplateParams> templateParamsList = queryUserTemplatePara();
            if (CollectionUtils.isNotEmpty(templateParamsList)) {
                Set<String> configuredParamKeys = templateParamsList.stream()
                        .map(AiCallTemplateParams::getParamKey)
                        .collect(Collectors.toSet());
                List<String> unconfiguredParams = req.getUserData().stream()
                        .filter(param -> !configuredParamKeys.contains(param))
                        .collect(Collectors.toList());
                if (CollectionUtils.isNotEmpty(unconfiguredParams)) {
                    throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE,
                            String.join("、", unconfiguredParams) + "未配置");
                }
            } else {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE,
                        String.join("、", req.getUserData()) + "未配置");
            }
        }

        String operator = ParameterThreadLocal.getName();
        AiRobotBaseInfo aiRobotBaseInfo = robotBaseInfos.get(0);

        String tenant = aiRobotBaseInfo.getTenant();
        String businessType = aiRobotBaseInfo.getBusinessType();
        String robotId = aiRobotBaseInfo.getAiRobotId();

        //预处理 aiRobotCharacter and aiRobotDialogueProcess
        preprocess(req, tenant, businessType);
        AiRobotBaseInfo baseInfo = robotBaseInfos.get(0);

        String aiRobotDialogueProcess;

        if (baseInfo.getScene() == 1) {
            preprocess(req, tenant, businessType);
            aiRobotDialogueProcess = req.getAiRobotDialogueProcess() == null ? "" : req.getAiRobotDialogueProcess();
        } else if (baseInfo.getScene() == 3) {
            // 客服文本机器人场景：不解析对话流程，保存渠道编码到baseInfo并校验唯一性
            aiRobotDialogueProcess = "";
            try {
                channelCheck(tenant, req.getChannels(), robotId);
            } catch (Exception e) {
                log.warn("客服文本机器人更新场景发生异常", e);
                return ResultDto.fail(CODE_FAIL, e.getMessage());
            }
        } else {
            // 新增AI外呼机器人角色特点逻辑处理
            handleUpdateRobotConfig(req);
            aiRobotDialogueProcess = req.getRobotDialogueRule() == null ? "" : JSON.toJSONString(req.getRobotDialogueRule());
        }

        String uid = ParameterThreadLocal.getUid();
        AiRobotVersionInfo versionInfo;
        boolean isUpdate = true;

        UserPromptInfo userPromptInfo = null;
        if(req.getUserPromptInfo() != null){
            userPromptInfo = req.getUserPromptInfo();
            userPromptInfo.setUserData(req.getUserData());
        }

        if (Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.INIT.getCode())) {
            // 复制
            if (req.getCopy() != null && req.getCopy()) {
                isUpdate = false;
                //新增机器人版本
                int nextVersion = aiRobotVersionInfo.getVersion() + 1;
                versionInfo = AiRobotVersionInfo.builder()
                        .tenant(tenant)
                        .aiRobotId(robotId)
                        .aiRobotTimbreKey(req.getTimbreKey())
                        .businessType(businessType)
                        .description(req.getDescription() == null ? "" : req.getDescription())
                        .aiRobotCharacter(req.getAiRobotCharacter() == null ? "" : req.getAiRobotCharacter())
                        .aiRobotDialogueProcess(aiRobotDialogueProcess)
                        .version(nextVersion)
                        .onlineDescription( "")
                        .status(AiRobotVersionStatus.INIT.getCode())
                        // 增加外呼机器人参数 begin
                        .agentId(req.getAgentId() == null ? "" : req.getAgentId())
                        .aiRobotDialogueLimit(req.getAiRobotDialogueLimit() == null ? "" : req.getAiRobotDialogueLimit())
                        .aiRobotSpecialScene(req.getAiRobotSpecialScene() == null ? "" : req.getAiRobotSpecialScene())
                        .llmId(req.getLlmId() == null ? "" : req.getLlmId())
                        .platform(req.getPlatform() == null ? "" : req.getPlatform())
                        .summaryId(req.getSummaryId() == null ? "" : req.getSummaryId())
                        .userData(req.getUserData() == null ? "" : JSONObject.toJSONString(req.getUserData()))
                        .userPromptInfo(userPromptInfo == null ? "" :JSONObject.toJSONString(userPromptInfo))
                        .systemPromptInfo(req.getSystemPromptInfo() == null ? "" : JSONObject.toJSONString(req.getSystemPromptInfo()))
                        // 增加外呼机器人参数 end
                        .createdBy(uid)
                        .updatedBy(uid)
                        .updaterName( operator)
                        .build();
                // 客服文本机器人场景：保存底部标签/知识分类到版本快照，常见问题从配置中心读取
                if (baseInfo.getScene() != null && baseInfo.getScene() == 3) {
                    versionInfo.setBottomTags(req.getBottomTags() == null ? "" : JSON.toJSONString(req.getBottomTags()));
                    versionInfo.setKnowledgeCategories(req.getKnowledgeCategories() == null ? "" : JSON.toJSONString(req.getKnowledgeCategories()));
                }
            } else {
                versionInfo = aiRobotVersionInfo;
                versionInfo.setAiRobotTimbreKey(req.getTimbreKey());
                versionInfo.setBusinessType(businessType);
                versionInfo.setDescription(req.getDescription() == null ? "" : req.getDescription());
                versionInfo.setOnlineDescription("");
                versionInfo.setAiRobotCharacter(req.getAiRobotCharacter() == null ? "" : req.getAiRobotCharacter());
                versionInfo.setAiRobotDialogueProcess(aiRobotDialogueProcess);
                // 增加外呼机器人参数 begin
                versionInfo.setAgentId(req.getAgentId() == null ? "" : req.getAgentId());
                versionInfo.setAiRobotDialogueLimit(req.getAiRobotDialogueLimit() == null ? "" : req.getAiRobotDialogueLimit());
                versionInfo.setAiRobotSpecialScene(req.getAiRobotSpecialScene() == null ? "" : req.getAiRobotSpecialScene());
                versionInfo.setLlmId(req.getLlmId() == null ? "" : req.getLlmId());
                versionInfo.setPlatform(req.getPlatform() == null ? "" : req.getPlatform());
                versionInfo.setSummaryId(req.getSummaryId() == null ? "" : req.getSummaryId());
                versionInfo.setUserData(req.getUserData() == null ? "" : JSONObject.toJSONString(req.getUserData()));
                versionInfo.setUserPromptInfo(JSONObject.toJSONString(userPromptInfo));
                versionInfo.setSystemPromptInfo(req.getSystemPromptInfo() == null ? "" : JSONObject.toJSONString(req.getSystemPromptInfo()));
                // 增加外呼机器人参数 end
                versionInfo.setUpdatedAt(new Date());
                versionInfo.setUpdatedBy(uid);
                versionInfo.setUpdaterName( operator);
                // 客服文本机器人场景：保存底部标签/知识分类到版本快照，常见问题从配置中心读取
                if (baseInfo.getScene() != null && baseInfo.getScene() == 3) {
                    versionInfo.setBottomTags(req.getBottomTags() == null ? "" : JSON.toJSONString(req.getBottomTags()));
                    versionInfo.setKnowledgeCategories(req.getKnowledgeCategories() == null ? "" : JSON.toJSONString(req.getKnowledgeCategories()));
                }
            }
        } else {
            isUpdate = false;
            //新增机器人版本
            int nextVersion = aiRobotVersionInfo.getVersion() + 1;
            versionInfo = AiRobotVersionInfo.builder()
                    .tenant(tenant)
                    .aiRobotId(robotId)
                    .aiRobotTimbreKey(req.getTimbreKey())
                    .businessType(businessType)
                    .description(req.getDescription() == null ? "" : req.getDescription())
                    .onlineDescription("")
                    .aiRobotCharacter(req.getAiRobotCharacter() == null ? "" : req.getAiRobotCharacter())
                    .aiRobotDialogueProcess(aiRobotDialogueProcess)
                    .version(nextVersion)
                    .status(AiRobotVersionStatus.INIT.getCode())
                    // 增加外呼机器人参数 begin
                    .agentId(req.getAgentId() == null ? "" : req.getAgentId())
                    .aiRobotDialogueLimit(req.getAiRobotDialogueLimit() == null ? "" : req.getAiRobotDialogueLimit())
                    .aiRobotSpecialScene(req.getAiRobotSpecialScene() == null ? "" : req.getAiRobotSpecialScene())
                    .llmId(req.getLlmId() == null ? "" : req.getLlmId())
                    .platform(req.getPlatform() == null ? "" : req.getPlatform())
                    .summaryId(req.getSummaryId() == null ? "" : req.getSummaryId())
                    .userData(req.getUserData() == null ? "" : JSONObject.toJSONString(req.getUserData()))
                    .userPromptInfo(JSONObject.toJSONString(userPromptInfo))
                    .systemPromptInfo(req.getSystemPromptInfo() == null ? "" : JSONObject.toJSONString(req.getSystemPromptInfo()))
                    // 增加外呼机器人参数 end
                    .createdBy(uid)
                    .updatedBy(uid)
                    .updaterName( operator)
                    .build();
            // 客服文本机器人场景：保存底部标签/知识分类到版本快照，常见问题从配置中心读取
            if (baseInfo.getScene() != null && baseInfo.getScene() == 3) {
                versionInfo.setBottomTags(req.getBottomTags() == null ? "" : JSON.toJSONString(req.getBottomTags()));
                versionInfo.setKnowledgeCategories(req.getKnowledgeCategories() == null ? "" : JSON.toJSONString(req.getKnowledgeCategories()));
            }
        }

        //从配置文件中获取音色提供商
        if (aiBotFeignClient.getTimbreConfigMap() != null && MapUtils.isNotEmpty(aiBotFeignClient.getTimbreConfigMap().getData())) {
            Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap().getData();
            TimbreConfig characterConfig = timbreConfigMap.get(req.getTimbreKey());
            if (characterConfig != null) {
                versionInfo.setAiRobotTimbreServiceProvider(characterConfig.getTimbreServiceProvider());
            }
        }
        boolean baseInfoUpdate = false;
        if (aiRobotBaseInfo.getName() != null && !aiRobotBaseInfo.getName().equals(req.getName())) {
            baseInfoUpdate = true;
            // 更新机器人名字
            aiRobotBaseInfo.setName(req.getName());
        }
        if (aiRobotBaseInfo.getIcon() == null || !aiRobotBaseInfo.getIcon().equals(req.getIcon())) {
            baseInfoUpdate = true;
            // 添加机器人图标
            aiRobotBaseInfo.setIcon(req.getIcon() == null ? "" : req.getIcon());
        }
        // 客服文本机器人场景：对比渠道编码差异，有变化则更新baseInfo.channels
        if (baseInfo.getScene() != null && baseInfo.getScene() == 3) {
            List<String> existingChannels = StringUtils.isNotEmpty(aiRobotBaseInfo.getChannels())
                    ? JSON.parseArray(aiRobotBaseInfo.getChannels(), String.class) : new ArrayList<>();
            List<String> newChannels = req.getChannels() != null ? req.getChannels() : new ArrayList<>();
            if (!new HashSet<>(existingChannels).equals(new HashSet<>(newChannels))) {
                aiRobotBaseInfo.setChannels(JSON.toJSONString(newChannels));
                baseInfoUpdate = true;
            }
        }
        if (baseInfoUpdate) {
            aiRobotBaseInfo.setUpdatedBy(uid);
            aiRobotBaseInfo.setUpdatedAt(new Date());
            aiRobotBaseInfoMapper.updateByPrimaryKey(aiRobotBaseInfo);
        }
        if (isUpdate) {
            aiRobotVersionInfoMapper.updateByPrimaryKey(versionInfo);
        } else {
            aiRobotVersionInfoMapper.save(versionInfo);
        }
        //为更新者自动授予拥有者权限
        authService.createAuth(robotId, aiRobotBaseInfo.getName());
        AiRobotSimpleVo aiRobotSimpleVo = AiRobotSimpleVo.builder()
                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                .name(aiRobotBaseInfo.getName())
                .version(versionInfo.getVersion())
                .robotVersionId(versionInfo.getId())
                .build();
        return ResultDto.success(aiRobotSimpleVo);
    }


    /**
     * 查询机器人list
     *
     * @param req 查询请求
     * @return 结果 机器人LIST DTO
     */
    public ResultDto<PageBean<AiRobotManageListResp>> getRobotList(AiRobotManageListReq req) {
        PageBean<AiRobotManageListResp> resultPage = new PageBean<>();
        List<AiRobotManageListResp> aiRobotManageListRespList = new ArrayList<>();
        Integer pageNo = req.getPageNo() == null ? 1 : req.getPageNo();
        Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
        PageHelper.startPage(pageNo, pageSize);
        cn.caijiajia.aibotengine.common.resp.ResultDto<List<BusinessOption>> resultDto = aiBotFeignClient.getAirobotsBusinessConfig(Lists.newArrayList());
        req.setTenants(Lists.newArrayList());
        if (resultDto != null && resultDto.getData() != null) {
            for (BusinessOption businessOption : resultDto.getData()) {
                req.getTenants().add(businessOption.getKey());
            }
        }
        if(CollectionUtils.isEmpty(req.getTenants())) {
            //没权限，返回空的list
            resultPage.setPageSize(pageSize);
            resultPage.setPageNum(pageNo);
            resultPage.setTotal(0);
            resultPage.setList(Collections.emptyList());
            return ResultDto.success(resultPage);
        }
        log.info("查询机器人list req:{}", req);
        Page<AiRobotBaseInfoWithVersion> aiRobotBaseInfoWithVersionPage = (Page<AiRobotBaseInfoWithVersion>) aiRobotBaseInfoMapper.selectAiRobotDetailListWithVersion(req);
        List<AiRobotBaseInfoWithVersion> aiRobotBaseInfoWithVersionList;
        if (aiRobotBaseInfoWithVersionPage == null || CollectionUtils.isEmpty(aiRobotBaseInfoWithVersionPage.getResult())) {
            //条件查询下没有机器人 返回空list
            resultPage.setPageSize(pageSize);
            resultPage.setPageNum(pageNo);
            resultPage.setTotal(0);
            resultPage.setList(Collections.emptyList());
            return ResultDto.success(resultPage);
        }
        aiRobotBaseInfoWithVersionList = aiRobotBaseInfoWithVersionPage.getResult();
        Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap() != null ? aiBotFeignClient.getTimbreConfigMap().getData() : null;
        Map<String, AiRobotBusinessConfig> airobotsBusinessConfigMap = aiBotFeignClient.getAirobotsBusinessConfigMap();

        // 提前查询当前用户的所有机器人权限，避免在循环中重复查询
        List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList = null;
        try {
            String currentUserId = ParameterThreadLocal.getUid();
            if (StringUtils.isNotEmpty(currentUserId)) {
                ParameterThreadLocal.setTenantCode("shuhe");
                cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq checkReq =
                        cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq.builder()
                                .dataResourceTypeCode("drt_jiqiren")
                                .applicationCode("collectioncore")
                                .userId(currentUserId)
                                .build();
                authList = dataAuthorizationApiFeignClient.findEffectiveDataAuth(checkReq);
                log.info("查询用户机器人权限成功, userId={}, 权限数量={}", currentUserId,
                        authList != null ? authList.size() : 0);
            }
        } catch (Exception e) {
            log.error("批量查询机器人权限失败", e);
        }

        //处理机器人版本资料
        for (AiRobotBaseInfoWithVersion aiRobotBaseInfoWithVersion : aiRobotBaseInfoWithVersionList) {
            AiRobotManageListResp aiRobotManageListResp = new AiRobotManageListResp();
            aiRobotManageListResp.setAiRobotId(aiRobotBaseInfoWithVersion.getAiRobotId());
            aiRobotManageListResp.setCreatorName(aiRobotBaseInfoWithVersion.getCreatorName());
            aiRobotManageListResp.setName(aiRobotBaseInfoWithVersion.getName());
            aiRobotManageListResp.setCreateTime(DateUtil.convertDateToStr(aiRobotBaseInfoWithVersion.getCreatedAt()));
            aiRobotManageListResp.setUpdateTime(DateUtil.convertDateToStr(aiRobotBaseInfoWithVersion.getUpdatedAt()));
            aiRobotManageListResp.setStatus(aiRobotBaseInfoWithVersion.getStatus());
            aiRobotManageListResp.setScene(aiRobotBaseInfoWithVersion.getScene());
            if (StringUtils.isNotEmpty(aiRobotBaseInfoWithVersion.getChannels())) {
                aiRobotManageListResp.setChannels(JSON.parseArray(aiRobotBaseInfoWithVersion.getChannels(), String.class));
            }
            aiRobotManageListResp.setUpdatedBy(aiRobotBaseInfoWithVersion.getUpdatedByName());
            String tenant = aiRobotBaseInfoWithVersion.getTenant();
            TenantEnum tenantEnum = TenantEnum.getByCode(StringUtils.upperCase(tenant));
            aiRobotManageListResp.setTenant(tenantEnum.getDesc());
            aiRobotManageListResp.setDataFlag(aiRobotBaseInfoWithVersion.getDataFlag());

            //转文字显示
            if (MapUtils.isNotEmpty(airobotsBusinessConfigMap)) {
                AiRobotBusinessConfig aiRobotBusinessConfig = airobotsBusinessConfigMap.get(StringUtils.upperCase(tenant));
                if (aiRobotBusinessConfig != null && CollectionUtils.isNotEmpty(aiRobotBusinessConfig.getBusinessLine())) {
                    Optional.ofNullable(aiRobotBusinessConfig.getBusinessLine())
                            .orElse(Collections.emptyList())
                            .stream()
                            .filter(businessLine -> Objects.equals(
                                    businessLine.getCode(),
                                    aiRobotBaseInfoWithVersion.getBusinessType()
                            ))
                            .findFirst()
                            .ifPresent(businessLine ->
                                    aiRobotManageListResp.setBusinessType(businessLine.getDesc())
                            );
                }
            }



            //生效中版本 展示生效中的版本号
            Integer version = aiRobotBaseInfoWithVersion.getEffectiveVersionNumber();
            if (version != null) {
                aiRobotManageListResp.setAvailableVersion(version);
                aiRobotManageListResp.setDescription(aiRobotBaseInfoWithVersion.getEffectiveVersionDescription());

            }

            //最新版本 展示最新版本，展示版本号+状态
            if (aiRobotBaseInfoWithVersion.getLatestVersionNumber() != null) {
                AiRobotVersionStatus aiRobotVersionStatusEnum = AiRobotVersionStatus.getEnum(aiRobotBaseInfoWithVersion.getLatestVersionStatus());
                if (aiRobotVersionStatusEnum != null) {
                    aiRobotManageListResp.setLatestVersion(aiRobotBaseInfoWithVersion.getLatestVersionNumber() + " - " + aiRobotVersionStatusEnum.getDesc());
                }
                if (version == null) {
                    aiRobotManageListResp.setDescription(aiRobotBaseInfoWithVersion.getLatestVersionDescription());
                }
            }

            //音色处理
            //1、获取生效中的版本的音色，若无生效中的版本则获取最新一个版本的音色
            //2、查询音色带有情感类型时，需要展示性感类型，逗号隔开，如温柔女声，伤心
            String timbreKey = StringUtils.isNotEmpty(aiRobotBaseInfoWithVersion.getEffectiveTimbreKey()) ? aiRobotBaseInfoWithVersion.getEffectiveTimbreKey() : aiRobotBaseInfoWithVersion.getLatestTimbreKey();
            if (StringUtils.isNotEmpty(timbreKey) && MapUtils.isNotEmpty(timbreConfigMap)) {
                TimbreConfig timbreConfig = timbreConfigMap.get(timbreKey);
                if (timbreConfig != null) {
                    //查询音色带有情感类型时，需要展示情感类型，逗号隔开，如：温柔女声，伤心
                    aiRobotManageListResp.setTimbreConfig(timbreConfig.getTimbreName() + " " + timbreConfig.getTimbreEmotion());
                    log.debug("设置音色配置成功，timbreKey={}, timbreName={}",
                            timbreKey, timbreConfig.getTimbreName());
                }
            }

            //头像处理
            String iconPath = aiRobotBaseInfoWithVersion.getIcon();
            aiRobotManageListResp.setIcon(iconPath);

            //权限角色处理（使用提前查询好的权限列表）
            String role = getRobotRole(
                    aiRobotBaseInfoWithVersion.getAiRobotId(),
                    aiRobotBaseInfoWithVersion.getCreatedBy(),
                    aiRobotBaseInfoWithVersion.getUpdatedBy(),
                    authList
            );
            aiRobotManageListResp.setRole(role);

            aiRobotManageListRespList.add(aiRobotManageListResp);
        }

        resultPage.setList(aiRobotManageListRespList);
        resultPage.setTotal(aiRobotBaseInfoWithVersionPage.getTotal());
        resultPage.setPageNum(pageNo);
        resultPage.setPageSize(pageSize);
        fillIConUrls(aiRobotManageListRespList);

        return ResultDto.success(resultPage);
    }

    /**
     * fillIConUrls ：填充icon地址
     *
     * @param aiRobotManageListRespList 机器人列表
     */
    private void fillExecuteIConUrls(List<AiRobotExecuteInfoResp> aiRobotManageListRespList) {
        if (aiRobotManageListRespList == null) {
            return;
        }
        List<String> iconPathList = aiRobotManageListRespList.stream().map(AiRobotExecuteInfoResp::getIcon)
                .filter(StringUtils::isNotEmpty).collect(Collectors.toList());
        Map<String, String> urlMap = aiRobotCommonService.generateIconUrlsByPath(iconPathList);
        for (AiRobotExecuteInfoResp aibot : aiRobotManageListRespList) {
            aibot.setIcon(urlMap.get(aibot.getIcon()));
        }
    }

    /**
     * fillIConUrls ：填充icon地址
     *
     * @param aiRobotManageListRespList 机器人列表
     */
    private void fillIConUrls(List<AiRobotManageListResp> aiRobotManageListRespList) {
        if (aiRobotManageListRespList == null) {
            return;
        }
        List<String> iconPathList = aiRobotManageListRespList.stream().map(AiRobotManageListResp::getIcon)
                .filter(StringUtils::isNotEmpty).collect(Collectors.toList());
        Map<String, String> urlMap = aiRobotCommonService.generateIconUrlsByPath(iconPathList);
        for (AiRobotManageListResp aibot : aiRobotManageListRespList) {
            aibot.setIcon(urlMap.get(aibot.getIcon()));
        }
    }


    /**
     * 机器人复制detail
     *
     * @param aiRobotId 机器人id
     * @return 机器人复制detail
     */
    public ResultDto<AiRobotManageResps> getRobotDetail(String aiRobotId) {
        if (StringUtils.isEmpty(aiRobotId)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        AiRobotManageResp aiRobotManageCopyResp = aiRobotBaseInfoMapper.selectCopyRobotDetailByAiRobotId(aiRobotId);
        fillCopyDetailData(aiRobotManageCopyResp, false);
        AiRobotManageResps result = new AiRobotManageResps();
        BeanUtils.copyProperties(aiRobotManageCopyResp, result);
        Integer scene  = aiRobotManageCopyResp.getScene();
        if(scene == 2){
            // 外呼场景
            result.setUserData(JSON.parseArray(aiRobotManageCopyResp.getUserData(), String.class));
            // 手动解析提示词：源对象为String，目标对象为UserPromptInfo/SystemPromptInfo，BeanUtils无法自动拷贝
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getUserPromptInfo())) {
                result.setUserPromptInfo(JSON.parseObject(aiRobotManageCopyResp.getUserPromptInfo(), UserPromptInfo.class));
            }
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getSystemPromptInfo())) {
                result.setSystemPromptInfo(JSON.parseObject(aiRobotManageCopyResp.getSystemPromptInfo(), SystemPromptInfo.class));
            }
        }
        // 客服文本机器人场景：反序列化底部标签/知识分类，常见问题从配置中心读取
        if (scene == 3) {
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getBottomTags())) {
                result.setBottomTags(JSON.parseArray(aiRobotManageCopyResp.getBottomTags(), BottomTagVo.class));
            }
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getKnowledgeCategories())) {
                result.setKnowledgeCategories(JSON.parseArray(aiRobotManageCopyResp.getKnowledgeCategories(), KnowledgeCategoryItemVo.class));
            }
            result.setCommonQuestions(getCommonQuestionsConfigVo(aiRobotManageCopyResp.getTenant()));
        }
        // 渠道编码列表反序列化（全场景通用）
        if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getChannels())) {
            result.setChannels(JSON.parseArray(aiRobotManageCopyResp.getChannels(), String.class));
        }
        return ResultDto.success(result);
    }



    /**
     * 机器人复制detail
     *
     * @param aiRobotId 机器人id
     * @return 机器人复制detail
     */
    public ResultDto<AiRobotManageResps> getRobotCopyDetail(String aiRobotId) {
        if (StringUtils.isEmpty(aiRobotId)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        AiRobotManageResp aiRobotManageCopyResp = aiRobotBaseInfoMapper.selectCopyRobotDetailByAiRobotId(aiRobotId);
        fillCopyDetailData(aiRobotManageCopyResp, true);

        AiRobotManageResps result = new AiRobotManageResps();
        BeanUtils.copyProperties(aiRobotManageCopyResp, result);
        Integer scene  = aiRobotManageCopyResp.getScene();
        if(scene == 2){
            // 外呼场景
            result.setUserData(JSON.parseArray(aiRobotManageCopyResp.getUserData(), String.class));
            // 手动解析提示词：源对象为String，目标对象为UserPromptInfo/SystemPromptInfo，BeanUtils无法自动拷贝
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getUserPromptInfo())) {
                result.setUserPromptInfo(JSON.parseObject(aiRobotManageCopyResp.getUserPromptInfo(), UserPromptInfo.class));
            }
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getSystemPromptInfo())) {
                result.setSystemPromptInfo(JSON.parseObject(aiRobotManageCopyResp.getSystemPromptInfo(), SystemPromptInfo.class));
            }
        }
        // 客服文本机器人场景：反序列化底部标签/知识分类，常见问题从配置中心读取
        if (scene == 3) {
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getBottomTags())) {
                result.setBottomTags(JSON.parseArray(aiRobotManageCopyResp.getBottomTags(), BottomTagVo.class));
            }
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getKnowledgeCategories())) {
                result.setKnowledgeCategories(JSON.parseArray(aiRobotManageCopyResp.getKnowledgeCategories(), KnowledgeCategoryItemVo.class));
            }
            result.setCommonQuestions(getCommonQuestionsConfigVo(aiRobotManageCopyResp.getTenant()));
        }
        // 渠道编码列表反序列化（全场景通用）
        if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getChannels())) {
            result.setChannels(JSON.parseArray(aiRobotManageCopyResp.getChannels(), String.class));
        }

        return ResultDto.success(result);
    }

    /**
     * 机器人复制detail
     *
     * @param aiRobotId 机器人id
     * @param version   version
     * @return 机器人复制detail
     */
    public ResultDto<AiRobotManageResps> getVersionCopyDetail(String aiRobotId, Integer version) {
        if (StringUtils.isEmpty(aiRobotId) || version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        AiRobotManageResp aiRobotManageCopyResp = aiRobotBaseInfoMapper.selectCopyDetailByAiRobotId(aiRobotId, version);
        fillCopyDetailData(aiRobotManageCopyResp, false);

        AiRobotManageResps result = new AiRobotManageResps();
        BeanUtils.copyProperties(aiRobotManageCopyResp, result);
        Integer scene  = aiRobotManageCopyResp.getScene();
        if(scene == 2){
            // 外呼场景
            result.setUserData(JSON.parseArray(aiRobotManageCopyResp.getUserData(), String.class));
            // 手动解析提示词：源对象为String，目标对象为UserPromptInfo/SystemPromptInfo，BeanUtils无法自动拷贝
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getUserPromptInfo())) {
                result.setUserPromptInfo(JSON.parseObject(aiRobotManageCopyResp.getUserPromptInfo(), UserPromptInfo.class));
            }
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getSystemPromptInfo())) {
                result.setSystemPromptInfo(JSON.parseObject(aiRobotManageCopyResp.getSystemPromptInfo(), SystemPromptInfo.class));
            }
        }
        // 客服文本机器人场景：反序列化底部标签/知识分类，常见问题从配置中心读取
        if (scene == 3) {
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getBottomTags())) {
                result.setBottomTags(JSON.parseArray(aiRobotManageCopyResp.getBottomTags(), BottomTagVo.class));
            }
            if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getKnowledgeCategories())) {
                result.setKnowledgeCategories(JSON.parseArray(aiRobotManageCopyResp.getKnowledgeCategories(), KnowledgeCategoryItemVo.class));
            }
            result.setCommonQuestions(getCommonQuestionsConfigVo(aiRobotManageCopyResp.getTenant()));
        }
        // 渠道编码列表反序列化（全场景通用）
        if (StringUtils.isNotEmpty(aiRobotManageCopyResp.getChannels())) {
            result.setChannels(JSON.parseArray(aiRobotManageCopyResp.getChannels(), String.class));
        }
        return ResultDto.success(result);
    }

    /**
     * 填写copy资料
     *
     * @param aiRobotManageCopyResp copyResp
     */
    private void fillCopyDetailData(AiRobotManageResp aiRobotManageCopyResp, boolean isCopyName) {
        if (aiRobotManageCopyResp == null) {
            return;
        }
        if (isCopyName) {
            aiRobotManageCopyResp.setName("复制：" + aiRobotManageCopyResp.getName());
        }
        String timbreKey = aiRobotManageCopyResp.getTimbreKey();
        if (StringUtils.isNotEmpty(timbreKey)) {
            if (aiBotFeignClient.getTimbreConfigMap() != null && MapUtils.isNotEmpty(aiBotFeignClient.getTimbreConfigMap().getData())) {
                Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap().getData();
                TimbreConfig timbreConfig = timbreConfigMap.get(timbreKey);
                if (timbreConfig != null) {
                    // 查询音色带有情感类型时，需要展示情感类型，逗号隔开，如：温柔女声，伤心
                    aiRobotManageCopyResp.setTimbreConfig(timbreConfig.getTimbreName() + " " + timbreConfig.getTimbreEmotion());
                    log.debug("设置音色配置成功，timbreKey={}, timbreName={}",
                            timbreKey, timbreConfig.getTimbreName());
                }
            }
        }
        Integer scene  = aiRobotManageCopyResp.getScene();
        if(scene == 2){
            // 外呼场景
            parseCallCharacter(aiRobotManageCopyResp);
            return;
        }
        // 客服文本机器人场景：不解析陪练的对话流程和角色特点
        if (scene == 3) {
            return;
        }
        parseDialogueProcess(aiRobotManageCopyResp);
        parseCharacter(aiRobotManageCopyResp);
    }

    /**
     * 从配置中心获取常见问题配置（JSON字符串，用于存入versionInfo）
     *
     * @param tenant 租户标识
     * @return 常见问题JSON字符串，无配置时返回空字符串
     */
    private String getCommonQuestionsConfig(String tenant) {
        if (configs.getCommonQuestionConfig() != null) {
            CommonQuestionVo vo = configs.getCommonQuestionConfig().get(tenant);
            if (vo != null) {
                return JSON.toJSONString(vo);
            }
        }
        return "";
    }

    /**
     * 从配置中心获取常见问题配置（CommonQuestionVo对象，用于接口响应）
     *
     * @param tenant 租户标识
     * @return CommonQuestionVo，无配置时返回null
     */
    private CommonQuestionVo getCommonQuestionsConfigVo(String tenant) {
        if (configs.getCommonQuestionConfig() != null) {
            return configs.getCommonQuestionConfig().get(tenant);
        }
        return null;
    }

    /**
     * 查询机器人版本列表
     *
     * @param aiRobotId 机器人id
     * @return 机器人版本列表
     */
    public ResultDto<List<AiRobotVersionResp>> queryAllVersionById(String aiRobotId) {
        if (StringUtils.isEmpty(aiRobotId)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, 0);
        AiRobotBaseInfo baseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (baseInfo == null) {
            return ResultDto.fail(CODE_FAIL, "机器人不存在");
        }
        List<AiRobotVersionInfo> aiRobotVersionInfos = aiRobotVersionInfoMapper.selectVersionListByAiRobotId(aiRobotId);
        // 没有版本
        if (CollectionUtils.isEmpty(aiRobotVersionInfos)) {
            return ResultDto.success(null);
        }
        List<AiRobotVersionResp> respList = aiRobotVersionInfos.stream()
                .map(info -> AiRobotVersionResp.builder()
                        .updateBy(info.getUpdatedBy())
                        .updateTime(DateUtil.convertDateToStr(info.getUpdatedAt()))
                        .version(info.getVersion())
                        .description(info.getOnlineDescription())
                        .status(info.getStatus())
                        .robotName(baseInfo.getName())
                        .grayRatioBefore(info.getGrayRatioBefore())
                        .build())
                .collect(Collectors.toList());
        return ResultDto.success(respList);
    }

    /**
     * 查询机器人版本列表
     *
     * @param req 机器人id, pageNo, PageSize
     * @return 机器人版本列表
     */
    public ResultDto<PageBean<AiRobotVersionResp>> queryVersionList(AiRobotVersionListReq req) {
        try {
            if (req == null || StringUtils.isEmpty(req.getAiRobotId())) {
                return ResultDto.fail(CODE_FAIL, "aiRobotId 不能为空");
            }
            String aiRobotId = req.getAiRobotId();
            Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
            condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, 0);
            AiRobotBaseInfo baseInfo = aiRobotBaseInfoMapper.findOne(condition);
            PageBean<AiRobotVersionResp> resultPage = new PageBean<>();
            if (baseInfo == null) {
                return ResultDto.success(resultPage);
            }
            Integer pageNo = req.getPageNo() == null ? 1 : req.getPageNo();
            Integer pageSize = req.getPageSize() == null ? 10 : req.getPageSize();
            PageHelper.startPage(pageNo, pageSize);
            Page<AiRobotVersionInfo> aiRobotVersionPage = (Page<AiRobotVersionInfo>) aiRobotVersionInfoMapper.selectVersionListByAiRobotId(aiRobotId);
            List<AiRobotVersionInfo> aiRobotVersionInfos;
            // 查询不到版本
            if (aiRobotVersionPage == null || CollectionUtils.isEmpty(aiRobotVersionPage.getResult())) {
                resultPage.setPageSize(pageSize);
                resultPage.setPageNum(pageNo);
                resultPage.setTotal(0);
                resultPage.setList(Collections.emptyList());
                return ResultDto.success(resultPage);
            }
            aiRobotVersionInfos = aiRobotVersionPage.getResult();
            //转versionInfo为AiRobotVersionResp
            String name = baseInfo.getName();
            List<AiRobotVersionResp> respList = aiRobotVersionInfos.stream()
                    .map(info -> AiRobotVersionResp.builder()
                            .updateBy(info.getUpdaterName())
                            .updateTime(DateUtil.convertDateToStr(info.getUpdatedAt()))
                            .version(info.getVersion())
                            .description(info.getOnlineDescription())
                            .status(info.getStatus())
                            .robotStatus(baseInfo.getStatus())
                            .grayRatioBefore(info.getGrayRatioBefore())
                            .tenant(baseInfo.getTenant())
                            .robotName(name)
                            .build())
                    .collect(Collectors.toList());

            resultPage.setPageSize(pageSize);
            resultPage.setPageNum(pageNo);
            resultPage.setTotal(aiRobotVersionPage.getTotal());
            resultPage.setList(respList);
            return ResultDto.success(resultPage);
        } catch (Exception e) {
            log.warn("机器人版本查询失败 e:{}", e.getMessage());
            return ResultDto.fail(CODE_FAIL, "机器人版本查询失败");
        }
    }

    /**
     * 查詢机器人详情
     *
     * @param aiRobotId 机器人id
     * @return 结果DTO
     */
    public ResultDto<AiRobotManageInfoResp> info(String aiRobotId) {
        AiRobotBaseInfoWithVersion aiRobotBaseInfoWithVersion = aiRobotBaseInfoMapper.selectAiRobotDetailWithVersion(aiRobotId);
        if (aiRobotBaseInfoWithVersion == null) {
            return ResultDto.fail(CODE_FAIL, "查不到机器人 id:" + aiRobotId);
        }
        AiRobotManageInfoResp aiRobotManageInfoResp = AiRobotManageInfoResp.builder()
                .aiRobotId(aiRobotBaseInfoWithVersion.getAiRobotId())
                .icon(aiRobotBaseInfoWithVersion.getIcon())
                .name(aiRobotBaseInfoWithVersion.getName())
                .tenant(aiRobotBaseInfoWithVersion.getTenant())
                .businessType(aiRobotBaseInfoWithVersion.getBusinessType())
                .scene(aiRobotBaseInfoWithVersion.getScene())
                .description(aiRobotBaseInfoWithVersion.getEffectiveVersionDescription())
                .build();


        //最新版本 展示最新版本，展示版本号+状态
        if (aiRobotBaseInfoWithVersion.getLatestVersionNumber() != null) {
            AiRobotVersionStatus aiRobotVersionStatusEnum = AiRobotVersionStatus.getEnum(aiRobotBaseInfoWithVersion.getLatestVersionStatus());
            aiRobotManageInfoResp.setLatestVersion(aiRobotBaseInfoWithVersion.getLatestVersionNumber() + " - " + aiRobotVersionStatusEnum.getDesc());
        }

        //音色
        //1、获取生效中的版本的音色，若无生效中的版本则获取最新一个版本的音色
        //2、查询音色带有情感类型时，需要展示性感类型，逗号隔开，如温柔女声，伤心
        String timbreKey = StringUtils.isNotEmpty(aiRobotBaseInfoWithVersion.getEffectiveTimbreKey()) ? aiRobotBaseInfoWithVersion.getEffectiveTimbreKey() : aiRobotBaseInfoWithVersion.getLatestTimbreKey();
        if (StringUtils.isNotEmpty(timbreKey)) {
            if (aiBotFeignClient.getTimbreConfigMap() != null && MapUtils.isNotEmpty(aiBotFeignClient.getTimbreConfigMap().getData())) {
                Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap().getData();
                TimbreConfig timbreConfig = timbreConfigMap.get(timbreKey);
                if (timbreConfig != null) {
                    // 查询音色带有情感类型时，需要展示情感类型，逗号隔开，如：温柔女声，伤心
                    aiRobotManageInfoResp.setTimbreConfig(timbreConfig.getTimbreName() + " - " + timbreConfig.getTimbreEmotion());
                    log.debug("設置音色配置成功，timbreKey={}, timbreName={}",
                            timbreKey, timbreConfig.getTimbreName());
                }
            }
        }

        return ResultDto.success(aiRobotManageInfoResp);
    }

    /**
     * 查詢机器人版本详情
     *
     * @param aiRobotId 机器人id
     * @param version   版本
     * @return 结果DTO
     */
    public ResultDto<AiRobotManageVersionInfoResps> versionInfo(String aiRobotId, Integer version) {
        AiRobotManageVersionInfoResp versionInfoResp = aiRobotBaseInfoMapper.selectAiRobotVersionByAiRobotIdAndVersion(aiRobotId, version);
        if (versionInfoResp == null) {
            return ResultDto.fail(CODE_FAIL, "查不到机器人 id:" + aiRobotId);
        }

        //音色
        String timbreKey = versionInfoResp.getTimbreKey();
        if (StringUtils.isNotEmpty(timbreKey)) {
            if (aiBotFeignClient.getTimbreConfigMap() != null && MapUtils.isNotEmpty(aiBotFeignClient.getTimbreConfigMap().getData())) {
                Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap().getData();
                TimbreConfig timbreConfig = timbreConfigMap.get(timbreKey);
                if (timbreConfig != null) {
                    // 查询音色带有情感类型时，需要展示情感类型，逗号隔开，如：温柔女声，伤心
                    versionInfoResp.setTimbreConfig(timbreConfig.getTimbreName() + " - " + timbreConfig.getTimbreEmotion());
                    log.debug("設置音色配置成功，timbreKey={}, timbreName={}",
                            timbreKey, timbreConfig.getTimbreName());
                }
            }
        }
        Integer scene  = versionInfoResp.getScene();
        AiRobotManageVersionInfoResps result = new AiRobotManageVersionInfoResps();
        if(scene == 2) {
            // 新增外呼场景兼容
            parseCallCharacter(versionInfoResp);
            // 外呼场景
            result.setUserData(JSON.parseArray(versionInfoResp.getUserData(), String.class));
            // 手动解析提示词：源对象为String，目标对象为UserPromptInfo/SystemPromptInfo，BeanUtils无法自动拷贝
            if (StringUtils.isNotEmpty(versionInfoResp.getUserPromptInfo())) {
                result.setUserPromptInfo(JSON.parseObject(versionInfoResp.getUserPromptInfo(), UserPromptInfo.class));
            }
            if (StringUtils.isNotEmpty(versionInfoResp.getSystemPromptInfo())) {
                result.setSystemPromptInfo(JSON.parseObject(versionInfoResp.getSystemPromptInfo(), SystemPromptInfo.class));
            }
        } else if (scene == 3) {
            // 客服文本机器人场景：反序列化底部标签/知识分类，常见问题从配置中心读取
            if (StringUtils.isNotEmpty(versionInfoResp.getBottomTags())) {
                result.setBottomTags(JSON.parseArray(versionInfoResp.getBottomTags(), BottomTagVo.class));
            }
            if (StringUtils.isNotEmpty(versionInfoResp.getKnowledgeCategories())) {
                result.setKnowledgeCategories(JSON.parseArray(versionInfoResp.getKnowledgeCategories(), KnowledgeCategoryItemVo.class));
            }
            result.setCommonQuestions(getCommonQuestionsConfigVo(versionInfoResp.getTenant()));
            // 渠道编码列表反序列化（全场景通用）
            if (StringUtils.isNotEmpty(versionInfoResp.getChannels())) {
                result.setChannels(JSON.parseArray(versionInfoResp.getChannels(), String.class));
            }
        } else {
            parseDialogueProcess(versionInfoResp);
            parseCharacter(versionInfoResp);
        }

        BeanUtils.copyProperties(versionInfoResp, result);
        return ResultDto.success(result);
    }


    /**
     * 创建测试任务
     *
     * @param aiRobotId 机器人ID
     * @param version   版本
     */
    public void createTestTask(String aiRobotId, Integer version) {
        if (StringUtils.isEmpty(aiRobotId) || version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        // 查不到机器人
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version)
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        if (!Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.INIT.getCode())
                && !aiRobotVersionInfo.getStatus().equals(AiRobotVersionStatus.IN_TEST.getCode())) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本非可测试状态，无法发起测试");
        }
        aiRobotVersionInfo.setStatus(AiRobotVersionStatus.IN_TEST.getCode());
        aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
        aiRobotVersionInfo.setUpdatedAt(new Date());
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);

        aiTaskManagerService.createTestTask(aiRobotBaseInfo, aiRobotVersionInfo);

    }


    /**
     * 查询机器人测试结果
     *
     * @param aiRobotId 机器人ID
     * @param version   机器人版本
     * @return 结果
     */
    public ResultDto<Object> queryTestResult(String aiRobotId, Integer version) {
        if (StringUtils.isEmpty(aiRobotId) || version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        // 查不到机器人
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }

        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version);
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }

        // 兼容AI外呼机器人的逻辑
        Integer scene = aiRobotBaseInfo.getScene() ;
        if(scene == 2){
            // 外呼场景
            // 构造查询条件，根据AI机器人ID和版本号查询测试报告
            Condition<AibotTaskTestReport> conditions = new Condition<>(AibotTaskTestReport.class);
            conditions.and().andEqual(AibotTaskTestReport::getAiRobotId, aiRobotId).andEqual(AibotTaskTestReport::getAiRobotVersion, version);
            List<AibotTaskTestReport> aibotTaskTestReports = aibotTaskTestReportMapper.findAllByConditionHints(conditions, new Hints<>().addSort("created_at", Direction.DESC));
            if(org.apache.commons.collections.CollectionUtils.isEmpty(aibotTaskTestReports)) {
                throw new CjjClientException(500, "测试结果不存在");
            }
            //返回最后一条记录
            AibotTaskTestReport aibotTaskTestReport = aibotTaskTestReports.get(0);
            return ResultDto.success(aibotTaskTestReport.getTestReport());
        }

        cn.caijiajia.aibotengine.common.resp.ResultDto<String> resp = aiTaskFeignClient.queryAiRobotTestResult(aiRobotBaseInfo.getAiRobotId(), aiRobotVersionInfo.getVersion());
        if(resp != null && resp.getData() != null) {
            return ResultDto.success(JSONObject.parse(resp.getData()));
        }
        return ResultDto.fail(500, resp.getMessage());
    }


    /**
     * 测试通过操作，更新机器人版本状态为审核中
     *
     * @param aiRobotId 机器人ID，不能为空
     * @param version   版本号，不能为空
     * @param taskRecordNo 测试任务记录号
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public void testPass(String aiRobotId, Integer version, String taskRecordNo, String description) {
        if (StringUtils.isEmpty(aiRobotId) || version == null || StringUtils.isEmpty(taskRecordNo) || StringUtils.isEmpty(description)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        // 查不到机器人
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        if (AiRobotStatus.OFFLINE.getCode().equals(aiRobotBaseInfo.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "当前机器人已下线，无法再提交上线审批");
        }
        // 查询机器人审批中版本信息
        Condition<AiRobotVersionInfo> approveCondition = new Condition<>(AiRobotVersionInfo.class);
        approveCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getStatus, AiRobotVersionStatus.IN_APPROVE.getCode())
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiRobotVersionInfo> approveList = aiRobotVersionInfoMapper.findAllByCondition(approveCondition);
        if (CollectionUtils.isNotEmpty(approveList)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "当前有版本在审批中，请审批完成后再提交");
        }
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version);
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        // 更新版本状态为审核中，并设置更新人和更新时间
        aiRobotVersionInfo.setStatus(AiRobotVersionStatus.IN_APPROVE.getCode());
        aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
        aiRobotVersionInfo.setOnlineDescription(description);
        aiRobotVersionInfo.setUpdatedAt(new Date());
        // 发起审批
        startBpmApprove(aiRobotBaseInfo, aiRobotVersionInfo);
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        // 测试任务完成
        aiTaskManagerService.updateTestTaskFinish(taskRecordNo, AiTaskDetailEnum.FINISH.getCode());
    }


    /**
     * 测试通过操作，更新机器人版本状态为审核中
     *
     * @param aiRobotId 机器人ID，不能为空
     * @param version   版本号，不能为空
     * @param taskRecordNo 测试任务记录号
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public void testNoPass(String aiRobotId, Integer version, String taskRecordNo) {
        if (StringUtils.isEmpty(aiRobotId) || version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        // 查不到机器人
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        if (AiRobotStatus.OFFLINE.getCode().equals(aiRobotBaseInfo.getStatus())) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "当前机器人已下线");
        }
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version);
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null || !aiRobotVersionInfo.getStatus().equals(AiRobotVersionStatus.IN_TEST.getCode())) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        // 更新版本状态为初始化，并设置更新人和更新时间
        aiRobotVersionInfo.setStatus(AiRobotVersionStatus.INIT.getCode());
        aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
        aiRobotVersionInfo.setUpdatedAt(new Date());

        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        // 测试任务完成
        aiTaskManagerService.updateTestTaskFinish(taskRecordNo, AiTaskDetailEnum.FINISH.getCode());
    }






    /**
     * 发起审批
     * @param aiRobotBaseInfo 基础信息
     * @param aiRobotVersionInfo 版本信息
     */
    private void startBpmApprove(AiRobotBaseInfo aiRobotBaseInfo, AiRobotVersionInfo aiRobotVersionInfo) {
        Map<String, Object> variables = new HashMap<>();
        Map<String, String> diyData = Maps.newHashMap();
        diyData.put("operateInfo", aiRobotBaseInfo.getName() + "版本" + aiRobotVersionInfo.getVersion() + "上线");
        try {
            diyData.put("testResultUrl", String.format(configs.getRobotInfoUrl(), URLEncoder.encode(aiRobotBaseInfo.getName(), "UTF-8"), aiRobotBaseInfo.getAiRobotId()));
        } catch (UnsupportedEncodingException e) {
            log.warn("测试结果链接编码异常");
            diyData.put("testResultUrl", StringUtils.EMPTY);
        }
        diyData.put("versionDescription", aiRobotVersionInfo.getOnlineDescription());
        diyData.put("aiRobotId", aiRobotBaseInfo.getAiRobotId());
        diyData.put("aiRobotVersion", aiRobotVersionInfo.getVersion().toString());
        variables.put("form", Lists.newArrayList());
        variables.put("dataMap", diyData);
        String title = "【AI机器人上线审核流程】";
        requestBpm(variables, title);
    }


    /**
     * 请求Bpm
     * @param variables 参数
     * @param titleName 标题
     */
    private Pair<String,String> requestBpm(Map<String, Object> variables, String titleName) {
        ProcessInstanceReq instanceReq = ProcessInstanceReq.builder()
                .issue(titleName)
                .processKey("aibot_robot_version_change")
                .variables(variables)
                .build();
        ProcessInstanceResp instanceResp;
        try {
            log.info("[{}]发起BPM流程接口startProcess请求参数：{}", ParameterThreadLocal.getUid(), JSON.toJSONString(instanceReq));
            instanceResp = flowplusFeignDelegator.startProcessV2(instanceReq);
            log.info("发起BPM流程接口startProcess响应结果：{}", JSON.toJSONString(instanceResp));
        } catch (Exception e) {
            log.warn("发起BPM流程接口startProcess发生异常：", e.getCause());
            throw new CjjServerException(CODE_FAIL, e.getMessage());
        }
        // BPM结果处理
        if (instanceResp == null || StringUtils.isEmpty(instanceResp.getId())) {
            // 响应错误
            throw new CjjServerException(CODE_FAIL, "发起BPM流程错误");
        }
        return Pair.of(instanceResp.getId(), instanceResp.getOrderNo());
    }




    /**
     * 审批通过操作
     *
     * @param aiRobotId 机器人ID，不能为空
     * @param version   版本号，不能为空
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public void onLineVersion(String aiRobotId, Integer version) {
        if (StringUtils.isEmpty(aiRobotId) || version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version);
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        //下线其他版本 查询机器人版本信息
        Condition<AiRobotVersionInfo> needOfflineCondition = new Condition<>(AiRobotVersionInfo.class);
        needOfflineCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getStatus, AiRobotVersionStatus.EFFECTIVE.getCode())
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo offlineVersion = aiRobotVersionInfoMapper.findOne(needOfflineCondition);
        if (offlineVersion != null) {
            offlineVersion.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
            offlineVersion.setUpdatedAt(new Date());
            aiRobotVersionInfoMapper.updateByPrimaryKey(offlineVersion);
        }


        // 更新版本状态为生效中，并设置更新人和更新时间
        aiRobotVersionInfo.setStatus(AiRobotVersionStatus.EFFECTIVE.getCode());
        aiRobotVersionInfo.setUpdatedAt(new Date());
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        if (Objects.equals(aiRobotBaseInfo.getStatus(), AiRobotStatus.INACTIVE.getCode())) {
            aiRobotBaseInfo.setStatus(AiRobotStatus.ACTIVE.getCode());
            aiRobotBaseInfo.setUpdatedAt(new Date());
            aiRobotBaseInfoMapper.updateByPrimaryKey(aiRobotBaseInfo);
        }

    }



    /**
     * 重置机器人版本状态
     *
     * @param version 机器人版本信息
     */
    public void resetAiRobotVersionStatus(AiRobotVersionInfo version) {
        version.setStatus(AiRobotVersionStatus.APPROVE_FAIL.getCode());
        version.setUpdatedAt(new Date());
        aiRobotVersionInfoMapper.updateByPrimaryKey(version);
    }


    /**
     * 查询机器人信息
     *
     * @param aiRobotId 机器人ID，不能为空
     * @return 机器人信息
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public ResultDto<AiRobotExecuteInfoResp> queryExecuteRobotInfo(String aiRobotId) {
        if (StringUtils.isEmpty(aiRobotId)) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        // 权限校验
        if (!checkAuth(aiRobotBaseInfo.getAiRobotId())) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "暂无该机器人权限");
        }
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getStatus, AiRobotVersionStatus.EFFECTIVE.getCode())
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }

        AiRobotExecuteInfoResp resp = AiRobotExecuteInfoResp.builder()
                .aiRobotId(aiRobotId)
                .icon(aiRobotBaseInfo.getIcon())
                .name(aiRobotBaseInfo.getName())
                .tenant(aiRobotBaseInfo.getTenant())
                .businessType(aiRobotBaseInfo.getBusinessType())
                .scene(aiRobotBaseInfo.getScene())
                .description(aiRobotVersionInfo.getDescription())
                .timbreKey(aiRobotVersionInfo.getAiRobotTimbreKey())
                .timbreServiceProvider(aiRobotVersionInfo.getAiRobotTimbreServiceProvider())
                .aiRobotCharacter(aiRobotVersionInfo.getAiRobotCharacter())
                .aiRobotDialogueProcess(aiRobotVersionInfo.getAiRobotDialogueProcess())
                .build();
        // 兼容AI外呼机器人的逻辑
        Integer scene = aiRobotBaseInfo.getScene() ;
        if(scene == 2){
            // 增加外呼机器人参数 begin
            resp.setAgentId(aiRobotVersionInfo.getAgentId() == null ? "" : aiRobotVersionInfo.getAgentId());
            resp.setAiRobotDialogueLimit(aiRobotVersionInfo.getAiRobotDialogueLimit() == null ? "" : aiRobotVersionInfo.getAiRobotDialogueLimit());
            resp.setAiRobotSpecialScene(aiRobotVersionInfo.getAiRobotSpecialScene() == null ? "" : aiRobotVersionInfo.getAiRobotSpecialScene());
            resp.setLlmId(aiRobotVersionInfo.getLlmId() == null ? "" : aiRobotVersionInfo.getLlmId());
            resp.setPlatform(aiRobotVersionInfo.getPlatform() == null ? "" : aiRobotVersionInfo.getPlatform());
            resp.setSummaryId(aiRobotVersionInfo.getSummaryId() == null ? "" : aiRobotVersionInfo.getSummaryId());
            resp.setUserData(aiRobotVersionInfo.getUserData() == null ? "" : JSONObject.toJSONString(aiRobotVersionInfo.getUserData()));
            resp.setUserPromptInfo(aiRobotVersionInfo.getUserPromptInfo() == null ? null : JSON.parseObject(aiRobotVersionInfo.getUserPromptInfo(), UserPromptInfo.class));
            resp.setSystemPromptInfo(aiRobotVersionInfo.getSystemPromptInfo() == null ? null : JSON.parseObject(aiRobotVersionInfo.getSystemPromptInfo(), SystemPromptInfo.class));
            // 增加外呼机器人参数 end
        }
        fillExecuteIConUrls(Lists.newArrayList(resp));
        return ResultDto.success(resp);
    }




    /**
     * 查询测试机器人信息
     *
     * @param robots 机器人ID和版本，不能为空
     * @return 机器人信息
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public ResultDto<List<AiRobotExecuteInfoResp>> batchQueryTestExecuteRobotInfo(List<Pair<String, Integer>> robots) {
        List<AiRobotExecuteInfoResp> result = new ArrayList<>();
        for (Pair<String, Integer> entry : robots) {
            String aiRobotId = entry.getKey();
            Integer version = entry.getValue();
            Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
            condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
            if (aiRobotBaseInfo == null) {
                continue;
            }
            // 查询机器人版本信息
            Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
            versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                    .andEqual(AiRobotVersionInfo::getVersion, version)
                    .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
            if (aiRobotVersionInfo == null) {
                continue;
            }
            result.add(AiRobotExecuteInfoResp.builder()
                    .aiRobotId(aiRobotId)
                    .icon(aiRobotBaseInfo.getIcon())
                    .name(aiRobotBaseInfo.getName())
                    .tenant(aiRobotBaseInfo.getTenant())
                    .businessType(aiRobotBaseInfo.getBusinessType())
                    .scene(aiRobotBaseInfo.getScene())
                    .description(aiRobotVersionInfo.getDescription())
                    .timbreKey(aiRobotVersionInfo.getAiRobotTimbreKey())
                    .timbreServiceProvider(aiRobotVersionInfo.getAiRobotTimbreServiceProvider())
                    .aiRobotCharacter(aiRobotVersionInfo.getAiRobotCharacter())
                    .aiRobotDialogueProcess(aiRobotVersionInfo.getAiRobotDialogueProcess())
                    .version(version)
                    .build());
        }
        fillExecuteIConUrls(result);
        return ResultDto.success(result);
    }


    /**
     * 查询测试机器人信息
     *
     * @param aiRobotId 机器人ID，不能为空
     * @param version 机器人版本
     * @return 机器人信息
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public ResultDto<AiRobotExecuteInfoResp> queryTestExecuteRobotInfo(String aiRobotId, Integer version) {
        if (StringUtils.isEmpty(aiRobotId)) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getVersion, version)
                .andEqual(AiRobotVersionInfo::getStatus, AiRobotVersionStatus.IN_TEST.getCode())
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        if(!checkAuth(aiRobotId)) {
            return ResultDto.fail(ErrorResponseConstant.SYSTEM_ERROR_CODE, "没有该机器人权限，请申请权限");
        }
        AiRobotExecuteInfoResp resp = AiRobotExecuteInfoResp.builder()
                .aiRobotId(aiRobotId)
                .icon(aiRobotBaseInfo.getIcon())
                .name(aiRobotBaseInfo.getName())
                .tenant(aiRobotBaseInfo.getTenant())
                .businessType(aiRobotBaseInfo.getBusinessType())
                .scene(aiRobotBaseInfo.getScene())
                .description(aiRobotVersionInfo.getDescription())
                .timbreKey(aiRobotVersionInfo.getAiRobotTimbreKey())
                .timbreServiceProvider(aiRobotVersionInfo.getAiRobotTimbreServiceProvider())
                .aiRobotCharacter(aiRobotVersionInfo.getAiRobotCharacter())
                .aiRobotDialogueProcess(aiRobotVersionInfo.getAiRobotDialogueProcess())
                .version( version)
                .build();
        // 兼容AI外呼机器人的逻辑
        Integer scene = aiRobotBaseInfo.getScene() ;
        if(scene == 2){
            // 增加外呼机器人参数 begin
            resp.setAgentId(aiRobotVersionInfo.getAgentId() == null ? "" : aiRobotVersionInfo.getAgentId());
            resp.setAiRobotDialogueLimit(aiRobotVersionInfo.getAiRobotDialogueLimit() == null ? "" : aiRobotVersionInfo.getAiRobotDialogueLimit());
            resp.setAiRobotSpecialScene(aiRobotVersionInfo.getAiRobotSpecialScene() == null ? "" : aiRobotVersionInfo.getAiRobotSpecialScene());
            resp.setLlmId(aiRobotVersionInfo.getLlmId() == null ? "" : aiRobotVersionInfo.getLlmId());
            resp.setPlatform(aiRobotVersionInfo.getPlatform() == null ? "" : aiRobotVersionInfo.getPlatform());
            resp.setSummaryId(aiRobotVersionInfo.getSummaryId() == null ? "" : aiRobotVersionInfo.getSummaryId());
            resp.setUserData(aiRobotVersionInfo.getUserData() == null ? "" : JSONObject.toJSONString(aiRobotVersionInfo.getUserData()));
            resp.setUserPromptInfo(aiRobotVersionInfo.getUserPromptInfo() == null ? null : JSON.parseObject(aiRobotVersionInfo.getUserPromptInfo(), UserPromptInfo.class));
            resp.setSystemPromptInfo(aiRobotVersionInfo.getSystemPromptInfo() == null ? null : JSON.parseObject(aiRobotVersionInfo.getSystemPromptInfo(), SystemPromptInfo.class));
            // 增加外呼机器人参数 end
        }
        fillExecuteIConUrls(Lists.newArrayList(resp));
        return ResultDto.success(resp);
    }



    /**
     * 查询机器人信息
     *
     * @param aiRobotIds 机器人ID列表，不能为空
     * @return 机器人信息
     * @throws CjjClientException 当参数为空、机器人不存在或版本信息不存在时抛出异常
     */
    public List<AiRobotExecuteInfoResp> queryExecuteRobotInfoList(List<String> aiRobotIds) {
        if (CollectionUtils.isEmpty(aiRobotIds)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andIn(AiRobotBaseInfo::getAiRobotId, aiRobotIds).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiRobotBaseInfo> aiRobotBaseInfoList = aiRobotBaseInfoMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(aiRobotBaseInfoList)) {
            log.info("机器人数据为空");
            return Lists.newArrayList();
        }
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andIn(AiRobotVersionInfo::getAiRobotId, aiRobotIds)
                .andEqual(AiRobotVersionInfo::getStatus, AiRobotVersionStatus.EFFECTIVE.getCode())
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiRobotVersionInfo> aiRobotVersionInfos = aiRobotVersionInfoMapper.findAllByCondition(versionInfoCondition);
        if (CollectionUtils.isEmpty(aiRobotVersionInfos)) {
            log.info("机器人版本数据为空");
            return Lists.newArrayList();        }
        Map<String, AiRobotVersionInfo> aiRobotVersionInfoMap = aiRobotVersionInfos.stream().collect(Collectors.toMap(AiRobotVersionInfo::getAiRobotId, aiRobotVersionInfo -> aiRobotVersionInfo, (aiRobotVersionInfo, aiRobotVersionInfo2) -> aiRobotVersionInfo));
        List<AiRobotExecuteInfoResp> aiRobotExecuteInfoRespList = new ArrayList<>();
        aiRobotBaseInfoList.forEach(
                aiRobotBaseInfo ->
                        aiRobotExecuteInfoRespList.add(AiRobotExecuteInfoResp.builder()
                                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                                .icon(aiRobotBaseInfo.getIcon())
                                .name(aiRobotBaseInfo.getName())
                                .tenant(aiRobotBaseInfo.getTenant())
                                .businessType(aiRobotBaseInfo.getBusinessType())
                                .scene(aiRobotBaseInfo.getScene())
                                .description(aiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? aiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getDescription() : "")
                                .timbreKey(aiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? aiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getAiRobotTimbreKey() : "")
                                .timbreServiceProvider(aiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? aiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getAiRobotTimbreServiceProvider() : "")
                                .aiRobotCharacter(aiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? aiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getAiRobotCharacter() : "")
                                .aiRobotDialogueProcess(aiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? aiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getAiRobotDialogueProcess() : "")
                                .version(aiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? aiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getVersion() : null)
                                .build())
        );
        fillExecuteIConUrls(aiRobotExecuteInfoRespList);
        return aiRobotExecuteInfoRespList;
    }


    /**
     * 机器人下线
     *
     * @param aiRobotId 机器人ID，不能为空
     * @return 机器人下线
     * @throws CjjClientException 当参数为空、机器人不存在抛出异常
     */
    public ResultDto<String> offLineRobot(String aiRobotId) {
        if (StringUtils.isEmpty(aiRobotId)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }

        Condition<AiRobotBaseInfo> conditions = new Condition<>(AiRobotBaseInfo.class);
        conditions.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(conditions);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        // 兼容AI外呼机器人的逻辑
        Integer scene = aiRobotBaseInfo.getScene() ;
        if(scene == 2 || scene == 3){
            Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
            condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                    .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            List<AiRobotVersionInfo> aiRobotVersionInfos = aiRobotVersionInfoMapper.findAllByCondition(condition);
            for (AiRobotVersionInfo aiRobotVersionInfo : aiRobotVersionInfos) {
                if(Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.EFFECTIVE.getCode())
                        || Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.IN_APPROVE.getCode()) || Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.GRAY_RELEASE.getCode())) {
                    aiRobotVersionInfo.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
                    aiRobotVersionInfo.setUpdatedAt(new Date());
                    aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
                    aiRobotVersionInfo.setUpdaterName(ParameterThreadLocal.getName());
                    aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
                }
            }
            aiRobotBaseInfoMapper.updateStatusByAiRobotId(aiRobotId, AiRobotStatus.OFFLINE.getCode(), ParameterThreadLocal.getUid());
            return ResultDto.success("aiRobotId: " + aiRobotId + " 已下线");
        }

        // 先查询有没有未结束的任务
        List<AiTaskManageListResp> aiTaskManageListResps = queryNotFinishedTaskByAirobotId(aiRobotId);
        if (CollectionUtils.isNotEmpty(aiTaskManageListResps)) {
            List<String> taskNoList = aiTaskManageListResps.stream()
                    .map(AiTaskManageListResp::getTaskNo)
                    .collect(Collectors.toList());
            if (CollectionUtils.isNotEmpty(taskNoList)) {
                return ResultDto.fail(CODE_FAIL, "当前机器人有" + taskNoList.size() + "个任务未结束，任务编号：{" + taskNoList + "}，请先结束任务再下线");
            }
        }
        Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
        condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiRobotVersionInfo> aiRobotVersionInfos = aiRobotVersionInfoMapper.findAllByCondition(condition);
        for (AiRobotVersionInfo aiRobotVersionInfo : aiRobotVersionInfos) {
            if(Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.EFFECTIVE.getCode())
                    || Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.IN_APPROVE.getCode())) {
                aiRobotVersionInfo.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
                aiRobotVersionInfo.setUpdatedAt(new Date());
                aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
                aiRobotVersionInfo.setUpdaterName(ParameterThreadLocal.getName());
                aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
            }
        }
        aiRobotBaseInfoMapper.updateStatusByAiRobotId(aiRobotId, AiRobotStatus.OFFLINE.getCode(), ParameterThreadLocal.getUid());
        List<AiTaskManageListResp> testTasks = queryNotFinishedTestTaskByAirobotId(aiRobotId);
        if (CollectionUtils.isNotEmpty(testTasks)) {
            for (AiTaskManageListResp testTask : testTasks) {
                // 测试任务完成
                Condition<AiTaskRecord> taskRecordCondition = new Condition<>(AiTaskRecord.class);
                taskRecordCondition.and().andEqual(AiTaskRecord::getTaskNo, testTask.getTaskNo())
                        .andEqual(AiTaskRecord::getIsDeleted, DeletedEnum.VALID.getCode())
                        .andEqual(AiTaskRecord::getStatus, AiTaskDetailEnum.IN_OPERATION.getCode());
                List<AiTaskRecord> aiTaskRecords = aiTaskRecordMapper.findAllByCondition(taskRecordCondition);
                for (AiTaskRecord aiTaskRecord : aiTaskRecords) {
                    aiTaskManagerService.updateTestTaskFinish(aiTaskRecord.getRecordNo(), AiTaskDetailEnum.NO_FINISH.getCode());
                    // 发送状态变更MQ消息
                    try {
                        AiTaskRecordStatusChangeBo statusChangeBo = AiTaskRecordStatusChangeBo.builder()
                                .taskRecordNo(aiTaskRecord.getRecordNo())
                                .uid(aiTaskRecord.getObjectId())
                                .status(AiTaskDetailEnum.NO_FINISH.getCode())
                                .build();
                        aiBotProducer.sendStatusChangeMsg(statusChangeBo);
                    } catch (Exception mqEx) {
                        log.error("发送任务明细状态变更MQ消息失败, recordNo={}", aiTaskRecord.getRecordNo(), mqEx);
                    }
                }
            }
        }
        return ResultDto.success("aiRobotId: " + aiRobotId + " 已下线");
    }

    /**
     * find all not finished task by ai robot id
     *
     * @param aiRobotId id
     * @return AiTaskManageListResp list
     */
    private List<AiTaskManageListResp> queryNotFinishedTaskByAirobotId(String aiRobotId) {
        AiTaskManageListReq req = AiTaskManageListReq.builder()
                .aiRobotIdList(Collections.singletonList(aiRobotId))
                .statusList(Arrays.asList(
                        AiTaskStatusEnum.WAIT.getCode(),
                        AiTaskStatusEnum.IN_OPERATION.getCode(),
                        AiTaskStatusEnum.SUSPENDED.getCode()
                ))
                .build();

        return aiTaskInfoMapper.queryAiTaskManagerByCondition(req);
    }


    /**
     * find all not finished task by ai robot id
     *
     * @param aiRobotId id
     * @return AiTaskManageListResp list
     */
    private List<AiTaskManageListResp> queryNotFinishedTestTaskByAirobotId(String aiRobotId) {
        AiTaskManageListReq req = AiTaskManageListReq.builder()
                .aiRobotIdList(Collections.singletonList(aiRobotId))
                .statusList(Arrays.asList(
                        AiTaskStatusEnum.WAIT.getCode(),
                        AiTaskStatusEnum.IN_OPERATION.getCode(),
                        AiTaskStatusEnum.SUSPENDED.getCode()
                ))
                .build();

        return aiTaskInfoMapper.queryAiTestTaskManagerByCondition(req);
    }



    /**
     * 机器人delete
     *
     * @param aiRobotId 机器人ID，不能为空
     * @return 机器人下线
     * @throws CjjClientException 当参数为空、机器人不存在抛出异常
     */
    public void softDeleteRobot(String aiRobotId) {
        if (StringUtils.isEmpty(aiRobotId)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }

        aiRobotBaseInfoMapper.softDeleteByAiRobotId(aiRobotId, ParameterThreadLocal.getUid());
    }

    /**
     * 机器人版本delete
     *
     * @param aiRobotId 机器人ID，不能为空
     * @param version   版本号，不能为空
     * @return 机器人下线
     * @throws CjjClientException 当参数为空、机器人不存在抛出异常
     */
    public void softDeleteRobot(String aiRobotId, Integer version) {
        if (StringUtils.isEmpty(aiRobotId) || version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
        }
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getVersion, version)
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人不存在");
        }
        String uid = ParameterThreadLocal.getUid();
        String operator = ParameterThreadLocal.getName();

        if (aiRobotVersionInfo.getStatus().equals(AiRobotVersionStatus.IN_TEST.getCode()) &&  !aiRobotVersionInfo.getCreatedBy().equals(uid)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "只有版本创建人才可以删除测试中的机器人版本");
        }
        aiRobotVersionInfoMapper.softDeleteByAiRobotIdAndVersion(aiRobotId, version, uid, operator);
        aiTaskFeignClient.updateAllTestResult(aiRobotId, version);
        // 确认是否没有其他版本了
        Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
        condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        if (aiRobotVersionInfoMapper.countByCondition(condition) == 0) {
            aiRobotBaseInfoMapper.softDeleteByAiRobotId(aiRobotId, ParameterThreadLocal.getUid());
        }
    }


    /**
     * 查询机器人信息
     *
     * @return 机器人信息
     */
    public List<AiRobotInfoResp> queryRobotInfo() {
        // 权限校验
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getStatus, AiRobotStatus.ACTIVE.getCode())
                .andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode())
                .andEqual(AiRobotBaseInfo::getScene,1);// 修改只返回陪练数据

        List<AiRobotBaseInfo> aiRobotBaseInfos = aiRobotBaseInfoMapper.findAllByCondition(condition);
        if (CollectionUtils.isEmpty(aiRobotBaseInfos)) {
            return new ArrayList<>();
        }
        cn.caijiajia.aibotengine.common.resp.ResultDto<Map<String, List<AiTaskAuthCodeResp>>> authResult = aiTaskFeignClient.authCode();
        List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList = null;
        try {
            ParameterThreadLocal.setTenantCode("shuhe");
            String currentUserId = ParameterThreadLocal.getUid();
            if (StringUtils.isNotEmpty(currentUserId)) {
                cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq checkReq =
                        cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq.builder()
                                .dataResourceTypeCode("drt_jiqiren")
                                .applicationCode("collectioncore")
                                .userId(currentUserId)
                                .build();
                authList = dataAuthorizationApiFeignClient.findEffectiveDataAuth(checkReq);
                log.info("查询用户机器人权限成功, userId={}, 权限数量={}", currentUserId,
                        authList != null ? authList.size() : 0);
            }
        } catch (Exception e) {
            log.error("批量查询机器人权限失败", e);
        }
        List<AiRobotBaseInfo> authFiltered = checkRobotAuthForUse(aiRobotBaseInfos, authResult, authList);
        if(CollectionUtils.isEmpty(authFiltered)) {
            return new ArrayList<>();
        }
        List<String> aiRobotIds = authFiltered.stream().map(AiRobotBaseInfo::getAiRobotId).collect(Collectors.toList());
        // 查询机器人版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andIn(AiRobotVersionInfo::getAiRobotId, aiRobotIds).
                andEqual(AiRobotVersionInfo::getStatus, AiRobotVersionStatus.EFFECTIVE.getCode()).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiRobotVersionInfo> aiRobotVersionInfos = aiRobotVersionInfoMapper.findAllByCondition(versionInfoCondition);
        Map<String, AiRobotVersionInfo> aiRobotVersionInfoMap = Maps.newHashMap();
        if (CollectionUtils.isNotEmpty(aiRobotVersionInfos)) {
            aiRobotVersionInfoMap = aiRobotVersionInfos.stream().collect(Collectors.toMap(AiRobotVersionInfo::getAiRobotId, aiRobotVersionInfo -> aiRobotVersionInfo, (key1, key2) -> key1));
        }
        log.info("aiRobotVersionInfos: {}", aiRobotVersionInfos);
        Map<String, AiRobotVersionInfo> finalAiRobotVersionInfoMap = aiRobotVersionInfoMap;
        return authFiltered.stream().map(aiRobotBaseInfo -> AiRobotInfoResp.builder()
                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                .name(aiRobotBaseInfo.getName())
                .tenant(aiRobotBaseInfo.getTenant())
                .description(finalAiRobotVersionInfoMap.containsKey(aiRobotBaseInfo.getAiRobotId()) ? finalAiRobotVersionInfoMap.get(aiRobotBaseInfo.getAiRobotId()).getDescription() : "")
                .build()
        ).collect(Collectors.toList());
    }



    /**
     * 查询机器人信息
     *
     * @return 机器人信息
     */
    public List<AiRobotInfoResp> queryRobotInfo(List<String> tenants) {
        //List<AiRobotBaseInfo> aiRobotBaseInfos = aiRobotBaseInfoMapper.findAll();
        // pf 修改只返回陪练数据
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getScene, 1);
        List<AiRobotBaseInfo> aiRobotBaseInfos = aiRobotBaseInfoMapper.findAllByCondition( condition);

        if (CollectionUtils.isEmpty(aiRobotBaseInfos)) {
            return new ArrayList<>();
        }

        return aiRobotBaseInfos.stream().map(aiRobotBaseInfo -> AiRobotInfoResp.builder()
                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                .name(aiRobotBaseInfo.getName())
                .tenant(aiRobotBaseInfo.getTenant())
                .build()
        ).collect(Collectors.toList());
    }





    /**
     * 查询业务线下的生效机器人
     *
     * @param tenant 机器人所属业务线
     * @return 机器人列表
     */
    public List<AiRobotSimpleVo> getActiveRobotListByTenant(String tenant, List<String> businessTypes, Boolean active) {

        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        if (StringUtils.isNotEmpty(tenant)) {
            condition.and().andEqual(AiRobotBaseInfo::getTenant, tenant);
        }
        if (CollectionUtils.isNotEmpty(businessTypes)) {
            condition.and().andIn(AiRobotBaseInfo::getBusinessType, businessTypes);
        }
        if (active != null && active) {
            condition.and().andEqual(AiRobotBaseInfo::getStatus, AiRobotStatus.ACTIVE.getCode());
        }
        condition.and().andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        List<AiRobotBaseInfo> aiRobotBaseInfos = aiRobotBaseInfoMapper.findAllByConditionHints(condition, new Hints().addSort("updated_at", Direction.DESC));
        List<AiRobotSimpleVo> results = Lists.newArrayList();
        cn.caijiajia.aibotengine.common.resp.ResultDto<Map<String, List<AiTaskAuthCodeResp>>> authResult = aiTaskFeignClient.authCode();
        List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList = null;
        try {
            ParameterThreadLocal.setTenantCode("shuhe");
            String currentUserId = ParameterThreadLocal.getUid();
            if (StringUtils.isNotEmpty(currentUserId)) {
                cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq checkReq =
                        cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq.builder()
                                .dataResourceTypeCode("drt_jiqiren")
                                .applicationCode("collectioncore")
                                .userId(currentUserId)
                                .build();
                authList = dataAuthorizationApiFeignClient.findEffectiveDataAuth(checkReq);
                log.info("查询用户机器人权限成功, userId={}, 权限数量={}", currentUserId,
                        authList != null ? authList.size() : 0);
            }
        } catch (Exception e) {
            log.error("批量查询机器人权限失败", e);
        }
        List<AiRobotBaseInfo> authFiltered = checkRobotAuth(aiRobotBaseInfos, authResult, authList);
        if(active != null && active) {
            // 如果只要生效中的机器人，用于任务新建，展示列表并展示是否有权限
            if (CollectionUtils.isEmpty(authFiltered)) {
                //权限角色处理（使用提前查询好的权限列表）
                return aiRobotBaseInfos.stream().map(aiRobotBaseInfo -> AiRobotSimpleVo.builder()
                        .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                        .name(aiRobotBaseInfo.getName())
                        .canAccess(false)
                        .createdBy(aiRobotBaseInfo.getCreatedBy())
                        .build()
                ).collect(Collectors.toList());
            } else {
                for (AiRobotBaseInfo aiRobotBaseInfo : aiRobotBaseInfos) {
                    //权限角色处理（使用提前查询好的权限列表）
                    String role = getRobotRole(
                            aiRobotBaseInfo.getAiRobotId(),
                            aiRobotBaseInfo.getCreatedBy(),
                            aiRobotBaseInfo.getUpdatedBy(),
                            authList
                    );
                    results.add(AiRobotSimpleVo.builder()
                            .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                            .name(aiRobotBaseInfo.getName())
                            .canAccess(StringUtils.isNotEmpty(role))
                            .createdBy(aiRobotBaseInfo.getCreatedBy())
                            .build());

                }
                // 根据权限排序
                results.sort(Comparator.comparing(AiRobotSimpleVo::getCanAccess).reversed());
                return results;
            }
        }
        // 查询机器人列表
        if (CollectionUtils.isEmpty(authList)) {
            return new ArrayList<>();
        }
        results = authFiltered.stream().map(aiRobotBaseInfo -> AiRobotSimpleVo.builder()
                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                .name(aiRobotBaseInfo.getName())
                .canAccess(true)
                .createdBy(aiRobotBaseInfo.getCreatedBy())
                .build()
        ).collect(Collectors.toList());

        return results;
    }


    /**
     * 机器人权限校验
     *
     * @param aiRobotBaseInfo 机器人
     * @return true/false
     */
    public boolean checkRobotAuth(AiRobotBaseInfo aiRobotBaseInfo) {
        cn.caijiajia.aibotengine.common.resp.ResultDto<Map<String, List<AiTaskAuthCodeResp>>> authResult = aiTaskFeignClient.authCode();
        // 获取角色权限，看是否有对应租户角色，不是普通用户就行
        if (authResult.isSuccess() && MapUtils.isNotEmpty(authResult.getData())) {
            if (authResult.getData().containsKey(aiRobotBaseInfo.getTenant())) {
                for (AiTaskAuthCodeResp authCodeResp : authResult.getData().get(aiRobotBaseInfo.getTenant())) {
                    if (authCodeResp.getRole().equals(AuthCodeRoleEnum.ADMIN) || authCodeResp.getRole().equals(AuthCodeRoleEnum.OPERATOR)
                            || authCodeResp.getRole().equals(AuthCodeRoleEnum.TRAINER) || authCodeResp.getRole().equals(AuthCodeRoleEnum.LEADER))  {
                        return true;
                    }
                }
            }
        }
        // 获取用户数据权限
        List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList = null;
        try {
            ParameterThreadLocal.setTenantCode("shuhe");
            String currentUserId = ParameterThreadLocal.getUid();
            if (StringUtils.isNotEmpty(currentUserId)) {
                cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq checkReq =
                        cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq.builder()
                                .dataResourceTypeCode("drt_jiqiren")
                                .applicationCode("collectioncore")
                                .userId(currentUserId)
                                .build();
                authList = dataAuthorizationApiFeignClient.findEffectiveDataAuth(checkReq);
                log.info("查询用户机器人权限成功, userId={}, 权限数量={}", currentUserId,
                        authList != null ? authList.size() : 0);
            }
        } catch (Exception e) {
            log.error("批量查询机器人权限失败", e);
        }
        String role = getRobotRole(aiRobotBaseInfo.getAiRobotId(), aiRobotBaseInfo.getCreatedBy(), aiRobotBaseInfo.getUpdatedBy(), authList);
        return StringUtils.isNotEmpty(role);
    }


    /**
     * 机器人权限校验
     *
     * @param aiRobotBaseInfos 机器人
     * @return true/false
     */
    public List<AiRobotBaseInfo> checkRobotAuth(List<AiRobotBaseInfo> aiRobotBaseInfos,cn.caijiajia.aibotengine.common.resp.ResultDto<Map<String, List<AiTaskAuthCodeResp>>> authResult , List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList ) {
        List<AiRobotBaseInfo> results = Lists.newArrayList();
        for (AiRobotBaseInfo aiRobotBaseInfo : aiRobotBaseInfos) {
            boolean hasPermission = false;

            // 获取角色权限，看是否有对应租户角色，不是普通用户就行
            if (authResult.isSuccess() && MapUtils.isNotEmpty(authResult.getData())) {
                if (authResult.getData().containsKey(aiRobotBaseInfo.getTenant())) {
                    for (AiTaskAuthCodeResp authCodeResp : authResult.getData().get(aiRobotBaseInfo.getTenant())) {
                        if (authCodeResp.getRole().equals(AuthCodeRoleEnum.ADMIN) || authCodeResp.getRole().equals(AuthCodeRoleEnum.OPERATOR)
                                || authCodeResp.getRole().equals(AuthCodeRoleEnum.TRAINER) || authCodeResp.getRole().equals(AuthCodeRoleEnum.LEADER))  {
                            hasPermission = true;
                            break;
                        }
                    }
                }
            }

            // 获取用户数据权限
            if (!hasPermission) {
                String role = getRobotRole(aiRobotBaseInfo.getAiRobotId(), aiRobotBaseInfo.getCreatedBy(), aiRobotBaseInfo.getUpdatedBy(), authList);
                if (StringUtils.isNotEmpty(role)) {
                    hasPermission = true;
                }
            }

            if (hasPermission) {
                results.add(aiRobotBaseInfo);
            }
        }
        return results;
    }



    /**
     * 机器人权限校验
     *
     * @param aiRobotBaseInfos 机器人
     * @return true/false
     */
    public List<AiRobotBaseInfo> checkRobotAuthForUse(List<AiRobotBaseInfo> aiRobotBaseInfos,cn.caijiajia.aibotengine.common.resp.ResultDto<Map<String, List<AiTaskAuthCodeResp>>> authResult , List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList ) {
        List<AiRobotBaseInfo> results = Lists.newArrayList();
        for (AiRobotBaseInfo aiRobotBaseInfo : aiRobotBaseInfos) {
            boolean hasPermission = false;

            // 获取角色权限，看是否有对应租户角色，不是普通用户就行
            if (authResult.isSuccess() && MapUtils.isNotEmpty(authResult.getData())) {
                if (authResult.getData().containsKey(aiRobotBaseInfo.getTenant())) {
                    for (AiTaskAuthCodeResp authCodeResp : authResult.getData().get(aiRobotBaseInfo.getTenant())) {
                        if (authCodeResp.getRole().equals(AuthCodeRoleEnum.ADMIN) || authCodeResp.getRole().equals(AuthCodeRoleEnum.OPERATOR)
                                || authCodeResp.getRole().equals(AuthCodeRoleEnum.TRAINER) || authCodeResp.getRole().equals(AuthCodeRoleEnum.LEADER))  {
                            hasPermission = true;
                            break;
                        }
                    }
                }
            }

            // 获取用户数据权限
            if (!hasPermission) {
                String role = getRobotRole(aiRobotBaseInfo.getAiRobotId(), aiRobotBaseInfo.getCreatedBy(), aiRobotBaseInfo.getUpdatedBy(), authList);
                if (StringUtils.isNotEmpty(role)) {
                    hasPermission = true;
                }
            }

            if (hasPermission) {
                results.add(aiRobotBaseInfo);
            }
        }
        return results;
    }





    /**
     * 根据权限列表获取机器人角色（优化版本，避免重复查询权限）
     *
     * @param aiRobotId 机器人ID
     * @param createdBy 创建人
     * @param updatedBy 更新人
     * @param authList 权限列表（提前查询好的）
     * @return 角色：owner/admin/user/空字符串
     */
    private String getRobotRole(String aiRobotId, String createdBy, String updatedBy,
                                List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList) {
        String currentUserId = ParameterThreadLocal.getUid();

        // 如果是创建人或更新人，返回owner
        if (StringUtils.isNotEmpty(currentUserId) &&
                (currentUserId.equals(createdBy) || currentUserId.equals(updatedBy))) {
            return "owner";
        }

        // 从传入的权限列表中查找
        if (CollectionUtils.isNotEmpty(authList)) {
            String targetResourceCode = "aibot_" + aiRobotId;
            for (cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo auth : authList) {
                if (targetResourceCode.equals(auth.getResourceOuterCode())) {
                    String operatingMetaCode = auth.getResourceOperatingMetaCode();
                    if ("dot_owner".equals(operatingMetaCode)) {
                        return "admin";
                    } else if ("dot_readwrite".equals(operatingMetaCode)) {
                        return "user";
                    }
                }
            }
        }

        return "";
    }



    /**
     * 机器人权限校验
     *
     * @param aiRobotId 机器人ID
     * @return true/false
     */
    public Boolean checkAuth(String aiRobotId) {
        // 权限校验
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, 0);
        AiRobotBaseInfo baseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (baseInfo == null) {
            log.info("机器人信息不存在：{}", aiRobotId);
        }

        if (AiRobotStatus.OFFLINE.getCode().equals(baseInfo.getStatus())) {
            throw new CjjClientException(500, "机器人已下线");
        }
        // 提前查询当前用户的所有机器人权限，避免在循环中重复查询
        List<cn.caijiajia.idaas.common.resp.vo.DataAuthorizationVo> authList = null;
        try {
            String currentUserId = ParameterThreadLocal.getUid();
            if (StringUtils.isNotEmpty(currentUserId)) {
                ParameterThreadLocal.setTenantCode("shuhe");
                cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq checkReq =
                        cn.caijiajia.idaas.common.req.authorization.DataAuthorizationCheckReq.builder()
                                .dataResourceTypeCode("drt_jiqiren")
                                .applicationCode("collectioncore")
                                .userId(currentUserId)
                                .build();
                authList = dataAuthorizationApiFeignClient.findEffectiveDataAuth(checkReq);
                log.info("查询用户机器人权限成功, userId={}, 权限数量={}", currentUserId,
                        authList != null ? authList.size() : 0);
            }
        } catch (Exception e) {
            log.error("批量查询机器人权限失败", e);
        }
        //权限角色处理（使用提前查询好的权限列表）
        String role = getRobotRole(
                baseInfo.getAiRobotId(),
                baseInfo.getCreatedBy(),
                baseInfo.getUpdatedBy(),
                authList
        );
        return StringUtils.isNotEmpty(role);
    }

    /**
     * 获取渠道列表
     *
     * @return {@link List }<{@link AiRobotChannelVo }>
     */
    public List<AiRobotChannelVo> getChannelList() {
        if (aiRobotChannels == null || aiRobotChannels.isEmpty()) {
            return Collections.emptyList();
        }
        return aiRobotChannels.values().stream()
                .map(dictItem -> AiRobotChannelVo.builder()
                        .channel(dictItem.getDictItemCode())
                        .channelName(dictItem.getDictItemName())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 查询所有机器人基础信息，支持按租户过滤，可选返回所有可用版本详情
     *
     * @param req 查询请求体，包含租户（可选）和是否查询可用版本标识
     * @return 机器人基础信息列表
     */
    public List<AiRobotBasicInfoResp> getAllRobotBasicInfo(AiRobotBasicInfoQueryReq req) {
        // 构建查询条件：未删除的机器人
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        if (CollectionUtils.isNotEmpty(req.getTenants())) {
            condition.and().andIn(AiRobotBaseInfo::getTenant, req.getTenants());
        }
        if (CollectionUtils.isNotEmpty(req.getStatusList())) {
            condition.and().andIn(AiRobotBaseInfo::getStatus, req.getStatusList());
        }
        if (CollectionUtils.isNotEmpty(req.getSceneList())) {
            condition.and().andIn(AiRobotBaseInfo::getScene, req.getSceneList());
        }
        condition.and().andEqual(AiRobotBaseInfo::getIsDeleted, 0);
        List<AiRobotBaseInfo> robotList = aiRobotBaseInfoMapper.findAllByConditionHints(
                condition, new Hints<>().addSort("updated_at", Direction.DESC));

        if (CollectionUtils.isEmpty(robotList)) {
            return Collections.emptyList();
        }

        // 转换为基础信息响应
        List<AiRobotBasicInfoResp> respList = robotList.stream()
                .map(baseInfo -> AiRobotBasicInfoResp.builder()
                        .aiRobotId(baseInfo.getAiRobotId())
                        .name(baseInfo.getName())
                        .icon(baseInfo.getIcon())
                        .tenant(baseInfo.getTenant())
                        .businessType(baseInfo.getBusinessType())
                        .scene(baseInfo.getScene())
                        .status(baseInfo.getStatus())
                        .creatorName(baseInfo.getCreatorName())
                        .channels(StringUtils.isNotEmpty(baseInfo.getChannels())
                                ? JSON.parseArray(baseInfo.getChannels(), String.class)
                                : Collections.emptyList())
                        .build())
                .collect(Collectors.toList());

        // 如果需要查询所有版本详情
        if (Boolean.TRUE.equals(req.getQueryAllVersions())) {
            for (AiRobotBasicInfoResp resp : respList) {
                List<AiRobotVersionInfo> allVersions = aiRobotVersionInfoMapper.selectVersionListByAiRobotId(resp.getAiRobotId());
                if (CollectionUtils.isNotEmpty(allVersions)) {
                    List<AiRobotVersionBasicResp> versionRespList = allVersions.stream()
                            .map(versionInfo -> AiRobotVersionBasicResp.builder()
                                    .version(versionInfo.getVersion())
                                    .description(versionInfo.getDescription())
                                    .onlineDescription(versionInfo.getOnlineDescription())
                                    .status(versionInfo.getStatus())
                                    .aiRobotTimbreKey(versionInfo.getAiRobotTimbreKey())
                                    .aiRobotTimbreServiceProvider(versionInfo.getAiRobotTimbreServiceProvider())
                                    .updatedBy(versionInfo.getUpdatedBy())
                                    .updaterName(versionInfo.getUpdaterName())
                                    .aiRobotDialogueLimit(versionInfo.getAiRobotDialogueLimit())
                                    .aiRobotSpecialScene(versionInfo.getAiRobotSpecialScene())
                                    .grayRatioBefore(versionInfo.getGrayRatioBefore())
                                    .grayRatioAfter(versionInfo.getGrayRatioAfter())
                                    .agentId(getVersionAgentId(resp.getScene(), versionInfo))
                                    .summaryId(versionInfo.getSummaryId())
                                    .llmId(versionInfo.getLlmId())
                                    .platform(versionInfo.getPlatform())
                                    .businessType(versionInfo.getBusinessType())
                                    .createdBy(versionInfo.getCreatedBy())
                                    .createdAt(versionInfo.getCreatedAt())
                                    .updatedAt(versionInfo.getUpdatedAt())
                                    .userData(StringUtils.isNotEmpty(versionInfo.getUserData())
                                            ? JSON.parseArray(versionInfo.getUserData(), String.class)
                                            : null)
                                    .bottomTags(StringUtils.isNotEmpty(versionInfo.getBottomTags())
                                            ? JSON.parseArray(versionInfo.getBottomTags(), BottomTagVo.class)
                                            : null)
                                    .knowledgeCategories(StringUtils.isNotEmpty(versionInfo.getKnowledgeCategories())
                                            ? JSON.parseArray(versionInfo.getKnowledgeCategories(), KnowledgeCategoryItemVo.class)
                                            : null)
                                    .commonQuestions(getCommonQuestionsConfigVo(versionInfo.getTenant()))
                                    .build())
                            .collect(Collectors.toList());
                    resp.setVersions(versionRespList);
                }
            }
        }

        return respList;
    }

    private String getVersionAgentId(Integer scene, AiRobotVersionInfo versionInfo) {
        if (AiRobotSceneEnum.TEXT.getCode().equals(scene)
                && StringUtils.isNotBlank(configs.getCustomerServiceAgentId())) {
            return configs.getCustomerServiceAgentId();
        }
        return versionInfo.getAgentId();
    }

    /**
     * 查询用户模板参数列表
     * <p>
     * 获取所有已启用且可见的AI外呼模板参数配置，并按更新时间降序排列。
     * </p>
     *
     * @return List<AiCallTemplateParamsVo> 返回用户模板参数列表，按更新时间降序排列；
     *         失败时返回错误信息
     */
    public List<AiCallTemplateParams> queryUserTemplatePara() {
        try {
            // 查询所有已启用且可见的模板参数
            Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
            condition.and().andEqual(AiCallTemplateParams::getDelFlag, 1).andEqual(AiCallTemplateParams::getVisible, 1);

            List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsMapper.findAllByCondition(condition);

            return aiCallTemplateParamsList;
        } catch (Exception e) {
            log.error("获取用户信息变量配置失败:{}", e.getMessage());
            return null;
        }
    }

    /**
     * 导出机器人提示词配置
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @param response HTTP响应
     * @throws IOException 写出文件异常
     */
    public void exportPromptConfig(String aiRobotId, Integer version, HttpServletResponse response) throws IOException {
        AiRobotBaseInfo aiRobotBaseInfo = getValidRobot(aiRobotId);
        AiRobotVersionInfo aiRobotVersionInfo = getValidRobotVersion(aiRobotId, version);

        JSONObject exportJson = new JSONObject();
        exportJson.put("user_prompt_info", parsePromptConfigValue(aiRobotVersionInfo.getUserPromptInfo()));
        exportJson.put("system_prompt_info", parsePromptConfigValue(aiRobotVersionInfo.getSystemPromptInfo()));
        exportJson.put("user_data", parsePromptConfigValue(aiRobotVersionInfo.getUserData()));

        String fileName = sanitizeFileName(aiRobotBaseInfo.getName()) + "-" + version + ".json";
        String encodedFileName = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + encodedFileName);
        response.getWriter().write(JSON.toJSONString(exportJson));
    }

    /**
     * 导入机器人提示词配置
     * @param aiRobotId 机器人id
     * @param version 机器人版本
     * @param file 配置文件
     * @return 结果DTO
     */
    public ResultDto<Void> importPromptConfig(String aiRobotId, Integer version, MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResultDto.fail(CODE_FAIL, "请上传配置文件");
        }
        String fileName = file.getOriginalFilename();
        if (StringUtils.isBlank(fileName) || !fileName.toLowerCase().endsWith(".json")) {
            return ResultDto.fail(CODE_FAIL, "仅支持导入json格式文件");
        }

        JSONObject importJson;
        try {
            importJson = JSON.parseObject(new String(file.getBytes(), "UTF-8"));
        } catch (Exception e) {
            log.warn("机器人提示词配置导入解析失败, aiRobotId={}, version={}, fileName={}, error={}", aiRobotId, version, fileName, e.getMessage());
            return ResultDto.fail(CODE_FAIL, "配置文件解析失败");
        }
        if (importJson == null) {
            return ResultDto.fail(CODE_FAIL, "配置文件解析失败");
        }

        getValidRobot(aiRobotId);
        AiRobotVersionInfo aiRobotVersionInfo = getValidRobotVersion(aiRobotId, version);
        if (!Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.INIT.getCode())
        && !Objects.equals(aiRobotVersionInfo.getStatus(), AiRobotVersionStatus.IN_TEST.getCode())) {
            return ResultDto.fail(CODE_FAIL, "仅可编辑版本支持导入配置");
        }

        String operatorId = ParameterThreadLocal.getUid();
        String operatorName = ParameterThreadLocal.getName();
        int updateCount = aiRobotVersionInfoMapper.updatePromptInfoByAiRobotIdAndVersion(
                aiRobotId,
                version,
                importJson.getString("user_prompt_info"),
                importJson.getString("system_prompt_info"),
                importJson.getString("user_data"),
                StringUtils.defaultIfBlank(operatorId, "SYS"),
                StringUtils.defaultIfBlank(operatorName, "SYS")
        );
        if (updateCount <= 0) {
            return ResultDto.fail(CODE_FAIL, "导入失败，当前版本不可编辑");
        }
        return ResultDto.success(null);
    }

    private AiRobotBaseInfo getValidRobot(String aiRobotId) {
        if (StringUtils.isBlank(aiRobotId)) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人id不能为空");
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(condition);
        if (aiRobotBaseInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人数据异常");
        }
        return aiRobotBaseInfo;
    }

    private AiRobotVersionInfo getValidRobotVersion(String aiRobotId, Integer version) {
        if (version == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本不能为空");
        }
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getVersion, version)
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        return aiRobotVersionInfo;
    }

    private Object parsePromptConfigValue(String promptConfig) {
        if (StringUtils.isBlank(promptConfig)) {
            return new JSONObject();
        }
        try {
            return JSON.parse(promptConfig);
        } catch (Exception e) {
            return promptConfig;
        }
    }

    private String sanitizeFileName(String fileName) {
        if (StringUtils.isBlank(fileName)) {
            return "机器人配置";
        }
        return fileName.replaceAll("[\\\\/:*?\"<>|]", "_");
    }
}
