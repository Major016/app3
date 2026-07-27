package cn.caijiajia.collectioncore.controller.aibot;

import cn.caijiajia.aibotengine.common.bo.*;
import cn.caijiajia.aibotengine.common.resp.deepspeaker.AiTaskAuthCodeResp;
import cn.caijiajia.aibotengine.feignclient.AiBotFeignClient;
import cn.caijiajia.collectioncore.common.req.deepspeaker.AiRobotLlmConfigsReq;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotConfigsOptionsResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotConfigsResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotLlmConfigsResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.RobotPromptInfoV2Resp;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.feign.TextEngineFeignClient;
import cn.caijiajia.collectioncore.service.aibot.AiRobotCommonService;
import cn.caijiajia.collectioncore.service.aibot.AiRobotManageService;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 文件名：AiRobotController
 * 创建日期：2025/10/16
 * 作者：wangtianqi
 */
@RestController
@RequestMapping("/airobot")
@Slf4j
@Api(tags = "机器人配置基础相关")
public class AiRobotCommonController {

    @Autowired
    private AiRobotCommonService aiRobotCommonService;

    @Autowired
    private AiRobotManageService aiRobotManageService;

    @Autowired
    private AiBotFeignClient aiBotFeignClient;

    @Autowired
    private Configs configs;

    @Autowired
    private TextEngineFeignClient textEngineFeignClient;

    /**
     * 机器人头像上传
     * @param file 头像file
     * @return 头像地址
     */
    @PostMapping("/upload/icon")
    @ApiOperation(value = "机器人头像上传")
    public ResultDto<String> uploadIcon(@RequestParam("file") MultipartFile file) {
        return aiRobotCommonService.uploadIcon(file);
    }

    /**
     * 下载机器人头像
     * @param iconPath 头像路径
     * @param response response
     * @return ResponseEntity 返回头像
     * @throws IOException IOException
     */
    @GetMapping("/download/icon")
    @ApiOperation(value = "机器人头像下载")
    public ResponseEntity downloadIcon(@RequestParam(value = "path") String iconPath, HttpServletResponse response) throws IOException {
        return aiRobotCommonService.downloadIcon(iconPath, response);
    }

    /**
     * 音色配置列表获取
     * @return 音色列表
     */
    @GetMapping("/config/timbreList")
    @ApiOperation(value = "音色配置列表获取")
    public List<TimbreConfig> timbreConfigList() {
        // aibotengine 迁移到cc 配置中心
        try {
            String aiRobotConfigTimbreConfig = configs.getAiRobotConfigTimbreConfig();
            if (StringUtils.isNotEmpty(aiRobotConfigTimbreConfig)) {
                List<TimbreConfig> list = JSON.parseArray(aiRobotConfigTimbreConfig, TimbreConfig.class);
                if (CollectionUtils.isNotEmpty(list)) {
                    return list;
                }
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    /**
     * 获取外呼机器人业务线或者业务类型配置下拉框数据
     *
     * @param businessKeys 业务线
     * @return 結果DTO placeholder
     */
    @PostMapping("/config/airobots")
    @ApiOperation(value = "获取业务线或者业务类型")
    public cn.caijiajia.aibotengine.common.resp.ResultDto<List<BusinessOption>> getAirobotsBusinessConfig(@RequestBody List<String> businessKeys) {
        return aiBotFeignClient.getAirobotsBusinessConfig(businessKeys);
    }

    /**
     * 获取机器人角色配置相关数据（陪练用）
     * @param businessKey 业务线
     * @param businessLine 业务类型
     * @return 結果DTO placeholder
     */
    @GetMapping("/config/role/placeholder")
    @ApiOperation(value = "获取机器人角色配置placeholder")
    public ResultDto<AiRobotRoleConfig> getAiRobotsRoleConfig(
            @RequestParam(value = "businessKey", required = true) String businessKey,
            @RequestParam(value = "businessLine", required = true) String businessLine) {
        // aibotengine 迁移到cc 配置中心
        // 参数校验
        if (StringUtils.isBlank(businessKey) || StringUtils.isBlank(businessLine)) {
            return ResultDto.success(null);
        }

        // 获取AI机器人角色配置
        Map<String, Map<String, AiRobotRoleConfig>> aiRobotRolePlaceholderConfig = configs.getAiRobotRolePlaceholderConfig();

        // 配置为空检查
        if (MapUtils.isEmpty(aiRobotRolePlaceholderConfig)) {
            return ResultDto.success(null);
        }

        // 获取业务类型对应的配置 - null安全检查
        Map<String, AiRobotRoleConfig> businessLineConfig =
                aiRobotRolePlaceholderConfig.get(businessKey);
        if (MapUtils.isEmpty(businessLineConfig)) {
            return ResultDto.success(null);
        }

        AiRobotRoleConfig aiRobotRoleConfig = businessLineConfig.get(businessLine);
        if (aiRobotRoleConfig == null) {
            return ResultDto.success(null);
        }
        AiRobotAgentConfigBO configBO = configs.getRobotAgentIdConfig().get(businessKey + ":" + businessLine);
        String dialogFlow = configBO.getDefaultDialogFlow();
        if (StringUtils.isNotEmpty(dialogFlow)) {
            log.info("机器人对话流程配置:{}", dialogFlow);
            aiRobotRoleConfig.setDialogueProcess(convertNumberedStepsToJson(dialogFlow));
        }
        return ResultDto.success(aiRobotRoleConfig);
    }

    /**
     * 将带编号的步骤文本转换为JSON格式
     * 支持格式: "1、第一步内容\n2、第二步内容" 或 "1 第一步内容\n2 第二步内容"
     * 返回: [{"step":"1","stepContent":"第一步内容"},{"step":"2","stepContent":"第二步内容"}...]
     * aibotengine 迁移到cc 配置中心
     * @param stepsText 带编号的步骤文本,每步用\n分隔
     * @return JSON字符串
     */
    public static String convertNumberedStepsToJson(String stepsText) {
        if (StringUtils.isBlank(stepsText)) {
            return "[]";
        }

        List<Map<String, String>> stepList = new ArrayList<>();

        // 按换行符分割，支持 \n 或实际换行符
        String[] lines = stepsText.split("\\n|\\\\n");

        for (String line : lines) {
            line = line.trim();
            if (StringUtils.isBlank(line)) {
                continue;
            }

            // 匹配以数字开头的内容
            if (line.matches("^\\d+.*")) {
                Map<String, String> stepMap = new HashMap<>();
                String stepNumber = "";
                String stepContent = "";

                // 优先匹配 "数字、内容" 或 "数字.内容"
                if (line.matches("^\\d+、.*")) {
                    int index = line.indexOf("、");
                    stepNumber = line.substring(0, index).trim();
                    stepContent = line.substring(index + 1).trim();
                } else if (line.matches("^\\d+\\..*")) {
                    int index = line.indexOf(".");
                    stepNumber = line.substring(0, index).trim();
                    stepContent = line.substring(index + 1).trim();
                } else {
                    // 匹配 "数字 内容" 或 "数字任意字符内容"
                    int i = 0;
                    while (i < line.length() && Character.isDigit(line.charAt(i))) {
                        i++;
                    }
                    if (i > 0 && i < line.length()) {
                        stepNumber = line.substring(0, i).trim();
                        stepContent = line.substring(i).trim();
                    }
                }

                if (StringUtils.isNotBlank(stepNumber) && StringUtils.isNotBlank(stepContent)) {
                    // 将数字转换为"第X步"格式
                    String stepLabel = convertNumberToStep(stepNumber);
                    stepMap.put("step", stepLabel);
                    stepMap.put("stepContent", stepContent);
                    stepList.add(stepMap);
                }
            }
        }

        return JSON.toJSONString(stepList);
    }

    /**
     * 将数字转换为中文步骤格式
     * 1 -> 第一步, 2 -> 第二步, ... 10 -> 第十步
     * aibotengine 迁移到cc 配置中心
     * @param number 数字字符串
     * @return 中文步骤格式 "第X步"
     */
    private static String convertNumberToStep(String number) {
        if (StringUtils.isBlank(number)) {
            return "";
        }

        try {
            int num = Integer.parseInt(number);
            String[] chineseNumbers = {"", "一", "二", "三", "四", "五", "六", "七", "八", "九", "十"};

            if (num >= 1 && num <= 10) {
                return "第" + chineseNumbers[num] + "步";
            } else if (num > 10 && num < 20) {
                // 11-19: 第十一步, 第十二步...
                return "第十" + chineseNumbers[num - 10] + "步";
            } else if (num >= 20 && num < 100) {
                // 20-99: 第二十步, 第二十一步...
                int tens = num / 10;
                int ones = num % 10;
                if (ones == 0) {
                    return "第" + chineseNumbers[tens] + "十步";
                } else {
                    return "第" + chineseNumbers[tens] + "十" + chineseNumbers[ones] + "步";
                }
            } else {
                // 超出范围，直接返回 "第N步"
                return "第" + number + "步";
            }
        } catch (NumberFormatException e) {
            return "第" + number + "步";
        }
    }

    /**
     * 根据对话模型获取外呼机器人默认提示词
     * @param dialogueModel 模型id
     * @return 結果DTO
     */
    @GetMapping("/config/call/role")
    @ApiOperation(value = "根据对话模型获取外呼机器人默认提示词")
    public ResultDto<AiRobotLlmConfigsResp> getAiCallPromptConfig(@RequestParam(value = "dialogueModel", required = true) String dialogueModel) {
        return textEngineFeignClient.llmConfigsPrompt(dialogueModel);
    }

    /**
     * 根据业务线和业务类型获取模型相关下拉框数据
     *
     * @param req 获取模型配置请求参数
     * @return 結果DTO
     */
    @PostMapping("/config/call/llm/info")
    @ApiOperation(value = "根据业务线和业务类型获取模型下拉框数据")
    public ResultDto<AiRobotConfigsResp> getAiCallLlmConfig(@RequestBody AiRobotLlmConfigsReq req) {
        ResultDto<AiRobotConfigsResp> resultDto = new ResultDto();
        AiRobotConfigsResp aiRobotConfigsResp = new AiRobotConfigsResp();
        if(StringUtils.isBlank(req.getBusinessType())){
            Map<String, List<AiRobotConfigsOptionsResp>> platform =configs.getPlatform();
            aiRobotConfigsResp.setPlatform(platform.get(req.getTenant())); // 供应商下拉框数据

            Map<String, List<AiRobotConfigsOptionsResp>>  agentId = configs.getAgent();
            aiRobotConfigsResp.setAgentId(agentId); // 智能体下拉框数据
            return resultDto.setData(aiRobotConfigsResp);
        }
        ResultDto<List<AiRobotConfigsOptionsResp>>  list =textEngineFeignClient.llmConfigs(req.getTenant(), req.getBusinessType());
        aiRobotConfigsResp.setLlmId(list.getData());// 对话模型下拉框数据

        Map<String,Map<String, List<AiRobotConfigsOptionsResp>>>  data = configs.getSummaryConf();
        List<AiRobotConfigsOptionsResp> summaryModel = data.get(req.getTenant()).get(req.getBusinessType());
        aiRobotConfigsResp.setSummaryId(summaryModel); // 总结模型下拉框数据

        resultDto.setData(aiRobotConfigsResp);

        return resultDto;
    }

    /**
     * 根据对话模型获取外呼机器人默认提示词 v2版本
     * @param dialogueModel 模型id
     * @return 結果DTO
     */
    @GetMapping("/config/call/role/v2")
    @ApiOperation(value = "根据对话模型获取外呼机器人默认提示词v2")
    public ResultDto<RobotPromptInfoV2Resp> getAiCallPromptConfigV2(@RequestParam(value = "dialogueModel", required = true) String dialogueModel) {
        return textEngineFeignClient.getRobotPromptInfoV2(dialogueModel);
    }

    /**
     * 根据业务线和业务类型获取模型相关下拉框数据 v2版本
     *
     * @param req 获取模型配置请求参数
     * @return 結果DTO
     */
    @PostMapping("/config/call/llm/info/v2")
    @ApiOperation(value = "根据业务线和业务类型获取模型下拉框数据v2")
    public ResultDto<AiRobotConfigsResp> getAiCallLlmConfigV2(@RequestBody AiRobotLlmConfigsReq req) {
        ResultDto<AiRobotConfigsResp> resultDto = new ResultDto();
        AiRobotConfigsResp aiRobotConfigsResp = new AiRobotConfigsResp();
        if(StringUtils.isBlank(req.getBusinessType())){
            Map<String, List<AiRobotConfigsOptionsResp>> platform =configs.getPlatform();
            aiRobotConfigsResp.setPlatform(platform.get(req.getTenant())); // 供应商下拉框数据

            Map<String, List<AiRobotConfigsOptionsResp>>  agentId = configs.getAgent();
            aiRobotConfigsResp.setAgentId(agentId); // 智能体下拉框数据
            return resultDto.setData(aiRobotConfigsResp);
        }
        ResultDto<List<AiRobotConfigsOptionsResp>>  list =textEngineFeignClient.getRobotRelationV2(req.getTenant(), req.getBusinessType());
        aiRobotConfigsResp.setLlmId(list.getData());// 对话模型下拉框数据

        Map<String,Map<String, List<AiRobotConfigsOptionsResp>>>  data = configs.getSummaryConf();
        List<AiRobotConfigsOptionsResp> summaryModel = data.get(req.getTenant()).get(req.getBusinessType());
        aiRobotConfigsResp.setSummaryId(summaryModel); // 总结模型下拉框数据

        resultDto.setData(aiRobotConfigsResp);

        return resultDto;
    }

}