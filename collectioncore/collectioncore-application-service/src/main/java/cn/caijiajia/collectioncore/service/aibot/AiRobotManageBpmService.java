package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.aibotengine.common.bo.BusinessOption;
import cn.caijiajia.aibotengine.common.bo.TimbreConfig;
import cn.caijiajia.aibotengine.feignclient.AiBotFeignClient;
import cn.caijiajia.aibotengine.feignclient.AiTaskFeignClient;
import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.aibot.AiRobotCallTestTemplateReq;
import cn.caijiajia.collectioncore.common.req.aibot.Emotion;
import cn.caijiajia.collectioncore.common.req.aibot.RobotDialogueRule;
import cn.caijiajia.collectioncore.common.req.aibot.Stage;
import cn.caijiajia.collectioncore.common.req.deepspeaker.*;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotApprovalDataResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotConfigsOptionsResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotTestTemplateResp;
import cn.caijiajia.collectioncore.common.vo.AiCallTemplateParamsVo;
import cn.caijiajia.collectioncore.common.vo.AiRobotSimpleVo;
import cn.caijiajia.collectioncore.common.vo.AiRobotTestEmotionBpm;
import cn.caijiajia.collectioncore.common.vo.AiRobotTestReportBpm;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.AiCallTemplateParamsStructMapper;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotStatus;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotVersionStatus;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.feign.TextEngineFeignClient;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateParamsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.*;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aicall.AiTimbreInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBaseInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotBpmVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AiRobotVersionInfo;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.AibotTaskTestReport;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.producer.AiBotProducer;
import cn.caijiajia.collectioncore.service.auth.AibotAuthService;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.idaas.feignclient.api.DataAuthorizationApiFeignClient;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import cn.caijiajia.mvc.exceptions.CjjServerException;
import cn.caijiajia.oaplus.common.v2.request.ProcessInstanceReq;
import cn.caijiajia.oaplus.common.v2.response.ProcessInstanceResp;
import cn.caijiajia.oaplus.v2.feignclient.FlowplusFeignDelegator;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Maps;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.curator.shaded.com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

import static cn.caijiajia.collectioncore.common.resp.ResultDto.CODE_FAIL;

/**
 * 机器人管理扩展服务类
 * 创建日期：2026/04/03
 * 作者：pf
 */
@Service
@Slf4j
public class AiRobotManageBpmService {
    @Autowired
    private AiBotFeignClient aiBotFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private TextEngineFeignClient textEngineFeignClient;

    @Resource
    private AiCallTemplateParamsMapper aiCallTemplateParamsMapper;

    /**
     * 对比机器人版本变更数据
     * <p>
     * 将新旧两个版本的机器人配置信息进行对比，提取各字段的变更前后的值，
     * 并存入Map中用于后续展示或审批流程。对比的字段包括基础信息、智能体配置、
     * 角色特点、对话规则和灰度比例等。
     * </p>
     *
     * @param diyData 用于存储对比结果的Map对象，key为字段名（Before/After后缀），value为对应的值
     * @param newVersion 新版本机器人配置信息，包含变更后的各项配置
     * @param oldVersion 旧版本机器人配置信息，包含变更前的各项配置
     */
    public void compareData(Map<String, String> diyData,AiRobotBpmVersionInfo newVersion,AiRobotBpmVersionInfo oldVersion,List<Map<String, List<Object>>> zdata,String testReport) {
        Map<String, List<Object>> bpmRuleContentBoData = new HashMap<>();
        if(oldVersion != null){
            // 用户信息
            diyData.put("userDialogueBefore", parseUserDataToString(oldVersion.getUserData()));
            // 机器人名称
            diyData.put("nameBefore",oldVersion.getName());
            // 租户
            diyData.put("tenantBefore", AiCallTenantEnum.DH.name().equals(oldVersion.getTenant())?"贷后":"电销");
            // 业务类型
            List<String> businessTypesOld = new ArrayList<>();
            businessTypesOld.add(oldVersion.getTenant());
            diyData.put("businessTypeBefore",getAirobotsBusinessDesc(businessTypesOld,oldVersion.getBusinessType()));

            // 音色key
            diyData.put("timbreKeyBefore",oldVersion.getAiRobotTimbreKey());
            // 机器人场景
            diyData.put("sceneBefore",oldVersion.getScene()==1?"陪练":"外呼");
            // 机器人描述
            diyData.put("descriptionBefore",oldVersion.getDescription());
            // 机器人平台
            Map<String, List<AiRobotConfigsOptionsResp>> platform =configs.getPlatform();
            List<AiRobotConfigsOptionsResp> platformList = platform.get(oldVersion.getTenant());
            platformList.forEach(item -> {
                if(item.getValue().equals(oldVersion.getPlatform())){
                    diyData.put("platformBefore",item.getLabel());
                }
            });

            // 智能体
            Map<String, List<AiRobotConfigsOptionsResp>>  agentId = configs.getAgent();
            agentId.forEach((key,value) -> {
                value.forEach(item -> {
                    if(item.getValue().equals(oldVersion.getAgentId())){
                        diyData.put("agentIdBefore",item.getLabel());
                    }
                });
            });

            // 机器人LLM模型
            ResultDto<List<AiRobotConfigsOptionsResp>>  list =textEngineFeignClient.getRobotRelationV2(oldVersion.getTenant(), oldVersion.getBusinessType());
            list.getData().forEach(item -> {
                if(item.getValue().equals(oldVersion.getLlmId())){
                    diyData.put("llmIdBefore",item.getLabel());
                }
            });

            // 机器人总结模型
            Map<String,Map<String, List<AiRobotConfigsOptionsResp>>>  data = configs.getSummaryConf();
            Map<String, List<AiRobotConfigsOptionsResp>> summaryId = data.get(oldVersion.getTenant());
            List<AiRobotConfigsOptionsResp> summaryModelOld =summaryId.get(oldVersion.getBusinessType());
            summaryModelOld.forEach(item -> {
                if(item.getValue().equals(oldVersion.getSummaryId())){
                    diyData.put("summaryIdBefore",item.getLabel());
                }
            });

            // 灰度比例
            diyData.put("grayRatioBefore",oldVersion.getGrayRatioBefore()==null?"0":oldVersion.getGrayRatioBefore().toString());

            // 用户提示词 开场白
            diyData.put("userOpeningSpeechBefore",oldVersion.getUserPromptInfo()==null?"":oldVersion.getUserPromptInfo().getOpeningSpeech());

            // 用户提示词 对话流程
            diyData.put("userDialogueProcessBefore",oldVersion.getUserPromptInfo()==null?"":oldVersion.getUserPromptInfo().getDialogueProcess());

            // 系统提示词 开场白
            diyData.put("sysOpeningSpeechBefore",oldVersion.getSystemPromptInfo()==null?"":oldVersion.getSystemPromptInfo().getOpeningSpeech());

            // 系统提示词 启用分段
            diyData.put("sysEnableStageConfigBefore",oldVersion.getSystemPromptInfo()==null?"":("0".equals(oldVersion.getSystemPromptInfo().getStageFlag())?"否":"是"));

            // 系统提示词 分段设置
            List<Object> stage = new ArrayList<>();
            List<Stage> stageConf = oldVersion.getSystemPromptInfo()==null?null:oldVersion.getSystemPromptInfo().getStageConf();
            if (CollectionUtils.isNotEmpty(stageConf)) {
                List<Stage> testReportBpmList = stageConf
                        .stream()
                        .map(item -> Stage.builder()
                                .stageType(item.getStage()+": "+item.getStageType())
                                .stageDesc(item.getStageDesc())
                                .build())
                        .collect(Collectors.toList());
                stage.addAll(testReportBpmList);
            }

            bpmRuleContentBoData.put("BO_EU_AI_ZUOXI_SC_BEFORE", stage); //K是子表表名 分段设置

            // 系统提示词 对话流程
            diyData.put("sysDialogueProcessBefore",oldVersion.getSystemPromptInfo()==null?"":oldVersion.getSystemPromptInfo().getProcessPrompt());

        }

        // 修改后版本数据
        // 用户信息
        diyData.put("userDialogueAfter", parseUserDataToString(newVersion.getUserData()));
        // 机器人名称
        diyData.put("nameAfter",newVersion.getName());
        // 租户
        diyData.put("tenantAfter",AiCallTenantEnum.DH.name().equals(newVersion.getTenant())?"贷后":"电销");
        // 业务类型

        List<String> businessTypesNew = new ArrayList<>();
        businessTypesNew.add(newVersion.getTenant());
        diyData.put("businessTypeAfter",getAirobotsBusinessDesc(businessTypesNew,newVersion.getBusinessType()));

        // 音色key
        diyData.put("timbreKeyAfter",newVersion.getAiRobotTimbreKey());
        // 机器人场景
        diyData.put("sceneAfter",newVersion.getScene()==1?"陪练":"外呼");
        // 机器人描述
        diyData.put("descriptionAfter",newVersion.getDescription());
        // 机器人平台
        Map<String, List<AiRobotConfigsOptionsResp>> platform =configs.getPlatform();
        List<AiRobotConfigsOptionsResp> platformList = platform.get(newVersion.getTenant());
        platformList.forEach(item -> {
            if(item.getValue().equals(newVersion.getPlatform())){
                diyData.put("platformAfter",item.getLabel());
            }
        });

        // 智能体
        Map<String, List<AiRobotConfigsOptionsResp>>  agentId = configs.getAgent();
        agentId.forEach((key,value) -> {
            value.forEach(item -> {
                if(item.getValue().equals(newVersion.getAgentId())){
                    diyData.put("agentIdAfter",item.getLabel());
                }
            });
        });

        // 机器人LLM模型
        ResultDto<List<AiRobotConfigsOptionsResp>>  listNew =textEngineFeignClient.getRobotRelationV2(newVersion.getTenant(), newVersion.getBusinessType());
        listNew.getData().forEach(item -> {
            if(item.getValue().equals(newVersion.getLlmId())){
                diyData.put("llmIdAfter",item.getLabel());
            }
        });

        // 机器人总结模型
        Map<String,Map<String, List<AiRobotConfigsOptionsResp>>>  data = configs.getSummaryConf();
        Map<String, List<AiRobotConfigsOptionsResp>> summaryId = data.get(newVersion.getTenant());
        List<AiRobotConfigsOptionsResp> summaryModelNew =summaryId.get(newVersion.getBusinessType());
        summaryModelNew.forEach(item -> {
            if(item.getValue().equals(newVersion.getSummaryId())){
                diyData.put("summaryIdAfter",item.getLabel());
            }
        });

        // 灰度比例
        diyData.put("grayRatioAfter",newVersion.getGrayRatioAfter()==null?"0":newVersion.getGrayRatioAfter().toString());

        // 用户提示词 开场白
        diyData.put("userOpeningSpeechAfter",newVersion.getUserPromptInfo()==null?"":newVersion.getUserPromptInfo().getOpeningSpeech());

        // 用户提示词 对话流程
        diyData.put("userDialogueProcessAfter",newVersion.getUserPromptInfo()==null?"":newVersion.getUserPromptInfo().getDialogueProcess());

        // 系统提示词 开场白
        diyData.put("sysOpeningSpeechAfter",newVersion.getSystemPromptInfo()==null?"":newVersion.getSystemPromptInfo().getOpeningSpeech());

        // 系统提示词 启用分段
        diyData.put("sysEnableStageConfigAfter",newVersion.getSystemPromptInfo()==null?"":("0".equals(newVersion.getSystemPromptInfo().getStageFlag())?"否":"是"));

        // 系统提示词 分段设置
        List<Object> stage = new ArrayList<>();
        List<Stage> stageConf = newVersion.getSystemPromptInfo()==null?null:newVersion.getSystemPromptInfo().getStageConf();
        if (CollectionUtils.isNotEmpty(stageConf)) {
            List<Stage> testReportBpmList = stageConf
                    .stream()
                    .map(item -> Stage.builder()
                            .stageType(item.getStage()+": "+item.getStageType())
                            .stageDesc(item.getStageDesc())
                            .build())
                    .collect(Collectors.toList());
            stage.addAll(testReportBpmList);
        }

        bpmRuleContentBoData.put("BO_EU_AI_ZUOXI_SC_AFTER", stage); //K是子表表名 分段设置

        // 系统提示词 对话流程
        diyData.put("sysDialogueProcessAfter",newVersion.getSystemPromptInfo()==null?"":newVersion.getSystemPromptInfo().getProcessPrompt());

        List<Object> bpmRuleContents = new ArrayList<>();
        // 将测试报告 JSON 字符串解析并转换为 AiRobotTestReportBpm 列表，填充到 BPM 子表数据中
        if (StringUtils.isNotBlank(testReport)) {
            List<AiRobotTestReportBpm> testReportBpmList = JSON.parseArray(testReport, AiRobotTestSubmitReq.AiRobotTestCallReport.class)
                    .stream()
                    .map(item -> AiRobotTestReportBpm.builder()
                            .REPORTKEY(item.getKey())
                            .REPORTDESC(item.getDesc())
                            .PASS(item.isPass() ? "通过" : "不通过")
                            .build())
                    .collect(Collectors.toList());
            bpmRuleContents.addAll(testReportBpmList);
        }

        bpmRuleContentBoData.put("BO_EU_AI_ZUOXI_TR", bpmRuleContents); //K是子表表名 测试报告子表



        zdata.add(bpmRuleContentBoData);
    }
    /**
     * 将 userData JSON 数组字符串解析为逗号分隔的普通字符串
     * <p>
     * userData 存储格式如 ["DXkhname","DXlstrat","LendCount"]，
     * 解析后拼接为 "DXkhname,DXlstrat,LendCount"。
     * </p>
     *
     * @param userDataJson JSON 数组字符串
     * @return 逗号分隔的字符串；为空时返回空字符串
     */
    private String parseUserDataToString(String userDataJson) {
        if (StringUtils.isBlank(userDataJson)) {
            return "";
        }
        List<String> paramKeyList = JSON.parseArray(userDataJson, String.class);
        if (CollectionUtils.isEmpty(paramKeyList)) {
            return "";
        }

        // 查询所有参数配置，构建 paramKey -> paramName 映射
        List<AiCallTemplateParams> templateParamsList = queryUserTemplatePara();
        Map<String, String> keyNameMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(templateParamsList)) {
            for (AiCallTemplateParams params : templateParamsList) {
                keyNameMap.put(params.getParamKey(), params.getParamName());
            }
        }

        // 根据 paramKey 查找 paramName，拼接格式：paramName paramKey
        List<String> result = new ArrayList<>();
        for (String paramKey : paramKeyList) {
            String paramName = keyNameMap.get(paramKey);
            if (StringUtils.isNotEmpty(paramName)) {
                result.add(paramName + " " + paramKey);
            } else {
                result.add(paramKey);
            }
        }
        return String.join(",", result);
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
     * 获取机器人业务配置描述
     * <p>
     * 根据业务键列表和指定的业务键，从AI Bot引擎服务中查询对应的业务配置信息，
     * 并返回匹配的业务配置的中文描述。
     * </p>
     *
     * @param businessKeys 业务键列表，用于批量查询业务配置选项
     * @param businessKey 指定的业务键，用于过滤出需要返回描述的具体业务配置
     * @return String 返回匹配的业务配置的中文描述；如果没有找到匹配项则抛出NoSuchElementException异常
     */
    public String getAirobotsBusinessDesc(List<String> businessKeys,String businessKey) {
        // 获取机器人业务配置
        cn.caijiajia.aibotengine.common.resp.ResultDto<List<BusinessOption>>  resultDto =aiBotFeignClient.getAirobotsBusinessConfig(businessKeys);
        List<BusinessOption> businessOptions = resultDto.getData();
        return businessOptions.stream().filter(businessOption -> businessOption.getKey().equals(businessKey)).findFirst().get().getDesc();

    }

}
