package cn.caijiajia.collectioncore.service.aibot;

import cn.caijiajia.aibotengine.common.bo.TimbreConfig;
import cn.caijiajia.aibotengine.feignclient.AiBotFeignClient;
import cn.caijiajia.campaignconf.common.cockpit.constant.DeletedEnum;
import cn.caijiajia.collectioncore.common.req.aibot.*;
import cn.caijiajia.collectioncore.common.req.deepspeaker.*;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotApprovalDataResp;
import cn.caijiajia.collectioncore.common.resp.deepspeaker.AiRobotTestTemplateResp;
import cn.caijiajia.collectioncore.common.vo.AiCallTemplateParamsVo;
import cn.caijiajia.collectioncore.common.vo.AiRobotSimpleVo;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.AiCallTemplateParamsStructMapper;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotBpmType;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotSceneEnum;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotStatus;
import cn.caijiajia.collectioncore.domain.enums.aibot.AiRobotVersionStatus;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallTemplateParamsMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBaseInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotBpmLogMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AiRobotVersionInfoMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.aibot.AibotTaskTestReportMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.dxaicll.DxAiCallRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aibot.*;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplateParams;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.dal.jdbc.mybatis.plus.dto.Condition;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Direction;
import cn.caijiajia.dal.jdbc.mybatis.plus.mapper.hints.Hints;
import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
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
public class AiRobotManageExpansionService {

    @Autowired
    private AiRobotBaseInfoMapper aiRobotBaseInfoMapper;

    @Autowired
    private AiRobotVersionInfoMapper aiRobotVersionInfoMapper;

    @Autowired
    private AiBotFeignClient aiBotFeignClient;
    @Resource
    private FlowplusFeignDelegator flowplusFeignDelegator;

    @Autowired
    private Configs configs;

    @Autowired
    private AiCallRecordMapper aiCallRecordMapper;

    @Resource
    private AibotTaskTestReportMapper aibotTaskTestReportMapper;

    @Resource
    private AiCallTemplateParamsMapper aiCallTemplateParamsMapper;

    @Autowired
    private AiCallTemplateParamsStructMapper aiCallTemplateParamsStructMapper;

    @Autowired
    private AiRobotManageBpmService aiRobotManageBpmService;

    @Autowired
    private DxAiCallRecordMapper dxAiCallRecordMapper;
    @Autowired
    private AiRobotBpmLogMapper aiRobotBpmLogMapper;

    /**
     * 查询外呼机器人测试模板数据
     * 根据租户和场景从配置中获取对应的测试模板列表
     *
     * @param req 外呼机器人测试模板请求参数，包含租户（业务线）和场景信息
     *            - tenant: 租户（业务线），不能为空
     *            - scene: 场景（1：陪练 2：外呼），不能为空
     * @return ResultDto<List<String>> 返回测试模板列表数据
     *         - data: 测试模板字符串列表，key 为"tenant_scene"格式
     *         - code: 200 表示成功，-1 表示失败
     *         - message: 成功或失败的描述信息
     */
    public ResultDto<List<AiRobotTestTemplateResp>>  queryAiRobotTestTemplate(AiRobotCallTestTemplateReq req) {
        List<AiRobotTestTemplateResp> aiRobotTestTemplateResps = new ArrayList<>();
        // 获取历史测试报告数据
        // 构造查询条件，根据AI机器人ID和版本号查询测试报告
        Condition<AibotTaskTestReport> conditions = new Condition<>(AibotTaskTestReport.class);
        conditions.and().andEqual(AibotTaskTestReport::getTaskRecordNo, req.getAiTaskRecordNo());
        List<AibotTaskTestReport> aibotTaskTestReports = aibotTaskTestReportMapper.findAllByConditionHints(conditions, new Hints<>().addSort("created_at", Direction.DESC));
        if(CollectionUtils.isEmpty(aibotTaskTestReports)) {
            String tenant = req.getTenant();
            Integer scene = req.getScene();
            Map<String,List<String>> testTemplate = configs.getTestTemplate();
            List<String> templates = testTemplate.get(tenant+"_"+scene);
            for (String template : templates){
                aiRobotTestTemplateResps.add(AiRobotTestTemplateResp.builder()
                        .key(template)
                        .build());
            }
        }else{
            //返回最后一条记录
            AibotTaskTestReport aibotTaskTestReport = aibotTaskTestReports.get(0);
            String testReport =aibotTaskTestReport.getTestReport();
            aiRobotTestTemplateResps = JSON.parseArray(testReport, AiRobotTestTemplateResp.class);
        }
        return ResultDto.success(aiRobotTestTemplateResps);
    }

    /**
     * 提交AI机器人测试结果
     * 该方法用于提交指定任务的测试报告，并更新任务执行记录的状态为已完成。
     * 如果测试报告中任意一项未通过，则整个测试结果标记为不通过。
     *
     * @param req 包含测试任务编号和测试报告列表的请求对象，不能为空
     * @return 提交结果
     */
    public ResultDto<Void> submitTestResult(AiRobotTestSubmitReq req) {
        // 测试结果提交 新逻辑实现 对接bpm 测试任务状态更新等等（包含测试通过 testPass or testNoPass 不通过）
        if (isGrayReqTextRobot(req)) {
            if ("submit_gray".equals(req.getType()) && req.getGrayReleaseReq() != null) {
                return aiRobotCallGray(req.getGrayReleaseReq());
            }
            return new ResultDto<>(ResultDto.CODE_SUCCESS, "提交成功");
        }

        // 校验当前测试版本是否进行了通话，是则校验通过；未进行过通话，报错提示：当前版本未进行测试，请测试后再提交测试结果；已进行通话则走后续流程
        Condition<AiCallRecord> taskCondition = new Condition<>(AiCallRecord.class);
        taskCondition.and().andEqual(AiCallRecord::getBizSerial, req.getTaskRecordNo());
        AiCallRecord aibotTaskExecuteRecord = aiCallRecordMapper.findOne(taskCondition);
        Long robotVersionId = null;
        String duration = null;
        if(!Objects.isNull(aibotTaskExecuteRecord)) {
            duration = aibotTaskExecuteRecord.getDuration();
            robotVersionId  = aibotTaskExecuteRecord.getRobotVersionId() ;
        }else {
            DxAiCallRecord dxAiCallRecord = dxAiCallRecordMapper.findOne(taskCondition);
            if(!Objects.isNull(dxAiCallRecord)){
                duration = dxAiCallRecord.getDuration();
                robotVersionId = dxAiCallRecord.getRobotVersionId() ;
            }
        }

        AiRobotVersionInfo aiRobotVersionInfo = robotVersionId == null ? null : aiRobotVersionInfoMapper.findByPrimaryKey(robotVersionId);
        if (isTextRobot(aiRobotVersionInfo)) {
            return new ResultDto<>(ResultDto.CODE_SUCCESS, "提交成功");
        }

        // 测试结果提交 新逻辑实现 对接bpm 测试任务状态更新等等（包含测试通过 testPass or testNoPass 不通过）
        if (StringUtils.isEmpty(req.getTaskRecordNo()) || CollectionUtils.isEmpty(req.getTestReport())) {
            return ResultDto.fail(500,"参数异常");
        }
        for (AiRobotTestSubmitReq.AiRobotTestCallReport testReport : req.getTestReport()) {
            if (StringUtils.isEmpty(testReport.getKey())) {
                return ResultDto.fail(500,"参数异常");
            }
            if (StringUtils.isNotEmpty(testReport.getDesc()) && testReport.getDesc().length() > 100) {
                return ResultDto.fail(500,"参数异常");
            }
        }

        if(StringUtils.isNotBlank(duration)) {
            // 通话必须大于1分钟，duration 格式为 HH:mm:ss
            String[] durationArr = duration.split(":");
            int durationHour = Integer.parseInt(durationArr[0]);
            int durationMinute = Integer.parseInt(durationArr[1]);
            int durationSecond = Integer.parseInt(durationArr[2]);
            int totalSeconds = durationHour * 3600 + durationMinute * 60 + durationSecond;
            if (totalSeconds < 10) {
                return new ResultDto<>(500, "当前版本未进行测试，请测试后再提交测试结果");
            }
        }else{
            return new ResultDto<>(500, "当前版本未进行测试，请测试后再提交测试结果");
        }

        // 获取当前操作员ID
        String operatorId = ParameterThreadLocal.getUid();
        // 判断所有测试项是否全部通过
        boolean isPass = true;
        for (AiRobotTestSubmitReq.AiRobotTestCallReport report : req.getTestReport()) {
            if (!report.isPass()) {
                isPass = false;
                break;
            }
        }

        // 构建并保存测试报告记录
        AibotTaskTestReport aibotTaskTestReport = AibotTaskTestReport.builder()
                .taskRecordNo(req.getTaskRecordNo())
                .testReport(JSON.toJSONString(req.getTestReport()))
                .testResult(isPass ? 1 : 2)
                .tenant(aiRobotVersionInfo.getTenant())
                .createdBy(operatorId)
                .createdAt(new Date())
                .updatedAt(new Date())
                .updatedBy(operatorId)
                .aiRobotId(aiRobotVersionInfo.getAiRobotId())
                .aiRobotVersion(aiRobotVersionInfo.getVersion())
                .build();

        // 判断是不是 提交&灰度上线 是则需要提交审批流程
        if ("submit_gray".equals(req.getType())) {
            // 测试通过, 提交审批
            if (isPass) {
                // 测试通过，提交审批
                AiRobotGrayReleaseReq grayReleaseReq = req.getGrayReleaseReq();
                ResultDto<Void> resultDto = testPass(grayReleaseReq, aibotTaskTestReport);
                log.info("测试通过，提交审批响应: {}", resultDto);
                if (!resultDto.isSuccess()) {
                    return new ResultDto<>(resultDto.getCode(), resultDto.getMessage());
                }
            } else {
                // 测试未通过，更新状态
                ResultDto<Void> resultDto = testNoPass(aiRobotVersionInfo.getAiRobotId(), aiRobotVersionInfo.getVersion(), req.getTaskRecordNo());
                if (!resultDto.isSuccess()) {
                    return new ResultDto<>(resultDto.getCode(), resultDto.getMessage());
                }
            }
        }

        aibotTaskTestReportMapper.save(aibotTaskTestReport);

        return new ResultDto<>(ResultDto.CODE_SUCCESS, "提交成功");
    }

    /**
     * 测试通过操作，更新机器人版本状态为灰度发布或生效中
     * <p>
     * 该方法用于处理机器人版本测试通过后的状态流转逻辑。主要功能包括：
     * 1. 校验机器人基础信息和状态（已下线的机器人无法提交）
     * 2. 检查是否存在审批中的版本（避免并发审批）
     * 3. 遍历灰度配置列表，验证参数并更新各版本的灰度比例、上线描述等信息
     * 4. 根据目标状态进行不同的处理：
     *    - 若目标状态为生效中且灰度比例为100%，则直接生效并更新机器人基础状态
     *    - 若目标状态为测试中，则转换为灰度发布状态
     * 5. 更新版本状态和灰度比例信息到数据库
     * </p>
     *
     * @param req 灰度发布请求对象，包含：
     *            - aiRobotId: 机器人ID
     *            - aiRobotGrays: 灰度配置列表，每个元素包含版本号、描述、目标状态、灰度比例等信息
     * @param aibotTaskTestReport 测试报告对象，包含测试报告内容（预留参数，当前未使用）
     * @return ResultDto<Void> 操作结果，成功返回空结果，失败时抛出CjjClientException异常
     * @throws CjjClientException 当出现以下情况时抛出异常：
     *                            - 机器人不存在或已下线
     *                            - 存在审批中的版本
     *                            - 参数不完整（aiRobotId、version、description为空）
     *                            - 机器人版本信息不存在
     */
    public ResultDto<Void> testPass(AiRobotGrayReleaseReq req, AibotTaskTestReport aibotTaskTestReport) {
        String aiRobotId = req.getAiRobotId();
        List<AiRobotGrayReleaseReq.AiRobotGray> aiRobotGrays  = req.getAiRobotGrays();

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
        List<AiRobotBpmLog>  data = aiRobotBpmLogMapper.selectApprovingByAiRobotId(aiRobotId);
        if (data != null && !data.isEmpty()) {
            log.warn("机器人版本上线：当前机器人有审批进行中，请等待审批完成，aiRobotId={}", aiRobotId);
            return ResultDto.fail(ResultDto.CODE_FAIL, "当前机器人有审批进行中，请等待审批完成");
        }

        AiRobotBpmVersionInfo oldVersion = null;
        AiRobotBpmVersionInfo newVersion = null;
        String operateInfo = null;
        String testReport = null;
        List<Integer> versions = new ArrayList<>();
        String versiondescription = null;

        for(AiRobotGrayReleaseReq.AiRobotGray aiRobotGray: aiRobotGrays){
            Integer version = aiRobotGray.getVersion();
            versions.add(version);// 灰度涉及到全部版本数据

            String description = aiRobotGray.getDescription();
            Integer status  =aiRobotGray.getStatus();
            if (StringUtils.isEmpty(aiRobotId) || version == null || StringUtils.isEmpty(description)) {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "参数异常");
            }

            // 查询机器人版本信息
            Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
            versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
            if (aiRobotVersionInfo == null) {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
            }

            aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
            aiRobotVersionInfo.setOnlineDescription(description);
            aiRobotVersionInfo.setUpdatedAt(new Date());
            // 更新变更后比例 bpm审批过后数据更新到grayRatioBefore
            aiRobotVersionInfo.setGrayRatioAfter(new BigDecimal(aiRobotGray.getGrayRatioAfter()));

            if(AiRobotVersionStatus.EFFECTIVE.getCode().equals(status)){
                oldVersion = createBpmInfo(aiRobotBaseInfo, aiRobotVersionInfo);
            }
            // 更新版本状态为审核中，并设置更新人和更新时间
            Integer statusF = null;
            if(AiRobotVersionStatus.IN_TEST.getCode().equals(status)){
                statusF = AiRobotVersionStatus.IN_APPROVE.getCode();
                // 发起审批
                operateInfo =aiRobotBaseInfo.getName()+"版本" + aiRobotVersionInfo.getVersion() + "灰度"+aiRobotVersionInfo.getGrayRatioAfter()+"%";
                testReport = aibotTaskTestReport.getTestReport();
                newVersion = createBpmInfo(aiRobotBaseInfo, aiRobotVersionInfo);
                versiondescription = aiRobotGray.getDescription();
                aiRobotVersionInfo.setStatus(statusF);
            }

            //aiRobotVersionInfo.setGrayRatioBefore(aiRobotVersionInfo.getGrayRatioAfter());// 都是审批通过需要处理的逻辑
            aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        }
        startBpmApprove(aiRobotId,versiondescription,operateInfo, AiRobotBpmType.gray.getCode(),newVersion,oldVersion,testReport,versions);
        return new ResultDto<>(ResultDto.CODE_SUCCESS, "提交成功");
    }

    /**
     * 发起审批
     * @param aiRobotId 机器人id
     * @param onlineDescription 上线版本说明
     * @param operateInfo 操作类型
     * @param type 审批类型 gray：灰度审批 online：上线审批 offline：下线审批
     * @param newVersion 新版本信息
     * @param oldVersion 旧版本信息
     * @param testReport 测试报告
     */
    private void startBpmApprove(String aiRobotId, String onlineDescription,String operateInfo,String type,AiRobotBpmVersionInfo newVersion
            ,AiRobotBpmVersionInfo oldVersion,String testReport,List<Integer> versions) {
        Map<String, Object> variables = new HashMap<>();
        Map<String, String> diyData = Maps.newHashMap();
        diyData.put("operateInfo", operateInfo);// 操作类型
        diyData.put("versionDescription", onlineDescription); // 版本说明

        // 业务数据（审批通过后需要的数据）
        diyData.put("aiRobotId", aiRobotId);// 机器人id
        diyData.put("aiRobotVersions", JSON.toJSONString(versions));// 涉及到机器人版本
        diyData.put("approvalVersion", newVersion.getVersion().toString());// 审理的版本号
        diyData.put("type", type);// 审批类型

        List<Map<String, List<Object>>> zdata = new ArrayList<>();

        // 灰度比对数据
        aiRobotManageBpmService.compareData(diyData,newVersion,oldVersion,zdata,testReport);


        variables.put("form", Lists.newArrayList());
        variables.put("dataMap", diyData);
        variables.put("zdata", zdata);  //如果存在子表 需要将子表数据放到K为zdata里面，K是固定的


        String title = "【AI外呼机器人审核流程】";
        Pair<String,String> instanceResp =requestBpm(variables, title);
        AiRobotBpmLog aiRobotBpmLog = AiRobotBpmLog.builder()
                .aiRobotId(aiRobotId)
                .version(newVersion.getVersion())
                .bpmProcessNo(instanceResp.getValue())
                .status(3)
                .createdBy(ParameterThreadLocal.getUid())
                .createdAt(new Date())
                .build();
        aiRobotBpmLogMapper.insertAiRobotBpmLog(aiRobotBpmLog);
    }

    /**
     * 请求Bpm
     * @param variables 参数
     * @param titleName 标题
     */
    private Pair<String,String> requestBpm(Map<String, Object> variables, String titleName) {
        ProcessInstanceReq instanceReq = ProcessInstanceReq.builder()
                .issue(titleName)
                .processKey("ai_zuoxi_robot")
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
     * 测试不通过操作，将机器人版本状态重置为初始化
     * <p>
     * 该方法用于处理机器人版本测试不通过后的状态回退逻辑。主要功能包括：
     * 1. 校验参数完整性（机器人ID和版本号）
     * 2. 校验机器人基础信息是否存在且未下线
     * 3. 校验版本信息是否存在且当前处于测试中状态
     * 4. 将版本状态重置为初始化状态，允许重新配置和提交测试
     * </p>
     *
     * @param aiRobotId 机器人ID，不能为空
     * @param version 版本号，不能为空，指定需要重置的版本
     * @param taskRecordNo 测试任务记录号（预留参数，当前未使用）
     * @return ResultDto<Void> 操作结果，成功返回空结果；失败时抛出CjjClientException异常
     * @throws CjjClientException 当出现以下情况时抛出异常：
     *                            - 参数为空（aiRobotId或version为空）
     *                            - 机器人不存在或已删除
     *                            - 机器人已下线
     *                            - 版本信息不存在或状态不是测试中
     */
    public ResultDto<Void>  testNoPass(String aiRobotId, Integer version, String taskRecordNo) {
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
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null || !aiRobotVersionInfo.getStatus().equals(AiRobotVersionStatus.IN_TEST.getCode())) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        // 更新版本状态为初始化，并设置更新人和更新时间
        aiRobotVersionInfo.setStatus(AiRobotVersionStatus.INIT.getCode());
        aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
        aiRobotVersionInfo.setUpdatedAt(new Date());

        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        return ResultDto.success(null);
    }

    /**
     * 查询机器人是否进行了外呼
     *
     * @param aiRobotId 机器人ID
     * @param version   机器人版本
     * @return 结果
     */
    public ResultDto<String> testRecord(String aiRobotId, Integer version) {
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
        versionInfoCondition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getVersion, version).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
        if (aiRobotVersionInfo == null) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }

        Long  id = aiRobotVersionInfo.getId();
        String tenant = aiRobotVersionInfo.getTenant();
        AiCallRecord aiCallRecord;
        if(AiCallTenantEnum.DH.name().equals(tenant)){
            aiCallRecord =aiCallRecordMapper.selectBizSerial(id);
        }else {
            aiCallRecord =dxAiCallRecordMapper.selectBizSerial(id);
        }
        if (aiCallRecord == null) {
            return ResultDto.fail(500,"未进行外呼");
        }

        Date updatedAt  = aiRobotVersionInfo.getUpdatedAt();

        if (updatedAt.getTime() > aiCallRecord.getUpdatedAt().getTime()) {
            return ResultDto.fail(500,"未进行外呼");
        }

        return ResultDto.success(aiCallRecord.getBizSerial());
    }

    /**
     * 查询机器人版本详情列表
     * 根据请求类型对版本数据进行过滤和排序：
     * - test/gray：返回生效中(5)、灰度中(7)以及本次操作版本号，按版本号降序
     * - offline：返回生效中(5)、灰度中(7)以及本次下线版本号，按版本号降序
     * - 其他类型：返回所有版本数据，不做过滤
     *
     * @param req 请求参数，包含机器人ID、操作类型、版本号
     * @return 版本详情列表
     */
    public ResultDto<List<AiRobotApprovalDataResp>> versionInfo(AiRobotCallVersionReq req) {
        String aiRobotId = req.getAiRobotId();   // 机器人id
        String type = req.getType();             // 请求类型 type：gray:灰度 test:提交灰度上线 online:上线 offline:下线
        Integer version = req.getVersion();      // 本次操作的版本号
        AiRobotBaseInfo aiRobotBaseInfo = getValidRobot(aiRobotId);
        if (isTextRobot(aiRobotBaseInfo) && "test".equals(type)) {
            type = "gray";
        }

        List<AiRobotVersionInfo> data = aiRobotVersionInfoMapper.selectVersionListByAiRobotId(aiRobotId);

        if (CollectionUtils.isEmpty(data)) {
            return ResultDto.success(Collections.emptyList());
        }

        List<AiRobotVersionInfo> filtered;

        if ("test".equals(type) || "gray".equals(type)) {
            // 返回生效中、灰度中以及本次操作版本号
            filtered = data.stream()
                    .filter(v -> AiRobotVersionStatus.EFFECTIVE.getCode().equals(v.getStatus())
                            || AiRobotVersionStatus.GRAY_RELEASE.getCode().equals(v.getStatus())
                            || v.getVersion().equals(version))
                    .collect(Collectors.toList());
        } else if ("offline".equals(type)) {
            // 返回生效中、灰度中以及本次下线版本号
            filtered = data.stream()
                    .filter(v -> AiRobotVersionStatus.EFFECTIVE.getCode().equals(v.getStatus())
                            || AiRobotVersionStatus.GRAY_RELEASE.getCode().equals(v.getStatus())
                            || v.getVersion().equals(version))
                    .collect(Collectors.toList());
        }else if ("online".equals(type)) {
            // 返回生效中、灰度中
            filtered = data.stream()
                    .filter(v -> AiRobotVersionStatus.EFFECTIVE.getCode().equals(v.getStatus())
                            || AiRobotVersionStatus.GRAY_RELEASE.getCode().equals(v.getStatus()))
                    .collect(Collectors.toList());
        }else {
            // 其他类型返回所有数据不做过滤
            filtered = data;
        }

        // 按版本号从大到小排序
        filtered.sort(Comparator.comparingInt(AiRobotVersionInfo::getVersion).reversed());

        // 转换为响应对象
        List<AiRobotApprovalDataResp> result = filtered.stream()
                .map(v -> AiRobotApprovalDataResp.builder()
                        .id(v.getId())
                        .aiRobotId(v.getAiRobotId())
                        .status(v.getStatus())
                        .description(v.getOnlineDescription())
                        .version(v.getVersion())
                        .grayRatioBefore(v.getGrayRatioBefore() != null ? v.getGrayRatioBefore().toPlainString() : null)
                        .build())
                .collect(Collectors.toList());

        return ResultDto.success(result);
    }
    /**
     * 更新机器人测试配置
     * <p>
     * 根据请求参数更新指定版本的机器人测试配置，包括角色特点、音色、对话规则等信息。
     * 该方法会构建角色特点的JSON字符串并更新到数据库中。
     * </p>
     *
     * @param aiRobotTestUpdateReq 机器人测试更新请求对象，包含以下信息：
     *                             - aiRobotId: 机器人ID
     *                             - version: 版本号
     *                             - personalityType: 性格类型（可选）
     *                             - occupation: 职业（可选）
     *                             - emotion: 情绪列表（可选）
     *                             - timbreKey: 音色键值
     *                             - aiRobotDialogueLimit: 对话限制
     *                             - aiRobotSpecialScene: 特殊场景
     *                             - robotDialogueRule: 机器人对话规则
     * @return ResultDto<AiRobotSimpleVo> 返回更新结果，成功时包含机器人的简化信息（机器人ID、版本号、版本ID）
     */
    public ResultDto<AiRobotSimpleVo> updateTest(AiRobotTestUpdateReq aiRobotTestUpdateReq) {
        try {
            Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
            condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotTestUpdateReq.getAiRobotId())
                    .andEqual(AiRobotVersionInfo::getVersion, aiRobotTestUpdateReq.getVersion()).andEqual(AiRobotVersionInfo::getIsDeleted, 0);
            AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(condition);

            AiRobotVersionInfo configurable = new AiRobotVersionInfo();
            configurable.setId(aiRobotVersionInfo.getId());

            String userData = aiRobotVersionInfo.getUserData();
            List<String> userDataList = JSON.parseArray(userData, String.class);

            JSONObject aiRobotCharacterJsonObject = new JSONObject();
            if (StringUtils.isNotEmpty(aiRobotTestUpdateReq.getPersonalityType())) {
                // 性格
                aiRobotCharacterJsonObject.put("personalityType", aiRobotTestUpdateReq.getPersonalityType());
            }
            if (StringUtils.isNotEmpty(aiRobotTestUpdateReq.getOccupation())) {
                // 职业
                aiRobotCharacterJsonObject.put("occupation", aiRobotTestUpdateReq.getOccupation());
            }
            if (CollectionUtils.isNotEmpty(aiRobotTestUpdateReq.getEmotion())) {
                // 情绪
                aiRobotCharacterJsonObject.put("emotion", aiRobotTestUpdateReq.getEmotion());
            }
            if (!aiRobotCharacterJsonObject.isEmpty()) {
                // 角色特点
                String aiRobotCharacterJsonString = aiRobotCharacterJsonObject.toJSONString();
                configurable.setAiRobotCharacter(aiRobotCharacterJsonString);
            }

            UserPromptInfo userPromptInfo = aiRobotTestUpdateReq.getUserPromptInfo();
            userPromptInfo.setUserData(userDataList);

            configurable.setUserPromptInfo(JSONObject.toJSONString(userPromptInfo));
            configurable.setSystemPromptInfo(JSONObject.toJSONString(aiRobotTestUpdateReq.getSystemPromptInfo()));

            configurable.setAiRobotTimbreKey(aiRobotTestUpdateReq.getTimbreKey());
            //从配置文件中获取音色提供商
            if (aiBotFeignClient.getTimbreConfigMap() != null && MapUtils.isNotEmpty(aiBotFeignClient.getTimbreConfigMap().getData())) {
                Map<String, TimbreConfig> timbreConfigMap = aiBotFeignClient.getTimbreConfigMap().getData();
                TimbreConfig characterConfig = timbreConfigMap.get(aiRobotTestUpdateReq.getTimbreKey());
                if (characterConfig != null) {
                    configurable.setAiRobotTimbreServiceProvider(characterConfig.getTimbreServiceProvider());
                }
            }
            configurable.setAiRobotDialogueLimit(aiRobotTestUpdateReq.getAiRobotDialogueLimit());
            configurable.setAiRobotSpecialScene(aiRobotTestUpdateReq.getAiRobotSpecialScene());
            configurable.setAiRobotDialogueProcess(JSON.toJSONString(aiRobotTestUpdateReq.getRobotDialogueRule()));
            aiRobotVersionInfoMapper.updateByPrimaryKey(configurable);
            AiRobotSimpleVo aiRobotSimpleVo = AiRobotSimpleVo.builder()
                    .aiRobotId(aiRobotVersionInfo.getAiRobotId())
                    .version(aiRobotVersionInfo.getVersion())
                    .robotVersionId(aiRobotVersionInfo.getId())
                    .build();
            return ResultDto.success(aiRobotSimpleVo);
        } catch (Exception e) {
            log.error("更新机器人测试配置失败:{}", e.getMessage());
            return ResultDto.fail(CODE_FAIL, "更新机器人测试配置失败");
        }
    }

    /**
     * 查询用户模板参数列表
     * <p>
     * 获取所有已启用且可见的AI外呼模板参数配置，并按更新时间降序排列。
     * </p>
     *
     * @return ResultDto<List<AiCallTemplateParamsVo>> 返回用户模板参数列表，按更新时间降序排列；
     *         失败时返回错误信息
     */
    public ResultDto<List<AiCallTemplateParamsVo>> queryUserTemplatePara() {
        try {
            // 查询所有已启用且可见的模板参数
            Condition<AiCallTemplateParams> condition = new Condition<>(AiCallTemplateParams.class);
            condition.and().andEqual(AiCallTemplateParams::getDelFlag, 1).andEqual(AiCallTemplateParams::getVisible, 1);

            List<AiCallTemplateParams> aiCallTemplateParamsList = aiCallTemplateParamsMapper.findAllByCondition(condition);

            // 数据库do转换成vo
            List<AiCallTemplateParamsVo> data = aiCallTemplateParamsList.stream()
                    .map(aiCallTemplateParams -> aiCallTemplateParamsStructMapper.mapTemplateParamsVo(aiCallTemplateParams))
                    .sorted(Comparator.comparing(AiCallTemplateParamsVo::getUpdatedAt).reversed())
                    .collect(Collectors.toList());

            return ResultDto.success(data);
        } catch (Exception e) {
            log.error("获取用户信息变量配置失败:{}", e.getMessage());
            return ResultDto.fail(CODE_FAIL, "获取用户信息变量配置失败");
        }
    }
    /**
     * 机器人灰度发布配置
     * <p>
     * 根据灰度发布请求更新指定机器人各版本的灰度比例、状态和描述信息。
     * 方法会校验所有灰度版本的比例之和是否等于100，然后逐条更新版本信息。
     * </p>
     *
     * @param grayReleaseReq 机器人灰度发布请求对象，包含灰度发布配置信息：
     *                           - grayReleaseReq: 灰度发布请求对象，包含：
     *                             - aiRobotId: 机器人ID
     *                             - aiRobotGrays: 灰度版本列表，每个元素包含版本号、灰度比例、状态和描述
     * @return ResultDto<Void> 操作结果，成功返回空结果，失败返回错误信息和错误码
     */
    public ResultDto<Void> aiRobotCallGray(AiRobotGrayReleaseReq grayReleaseReq) {
        try {
            String aiRobotId = grayReleaseReq.getAiRobotId();

            List<AiRobotBpmLog>  data = aiRobotBpmLogMapper.selectApprovingByAiRobotId(aiRobotId);
            if (data != null && !data.isEmpty()) {
                log.warn("机器人版本上线：当前机器人有审批进行中，请等待审批完成，aiRobotId={}", aiRobotId);
                return ResultDto.fail(ResultDto.CODE_FAIL, "当前机器人有审批进行中，请等待审批完成");
            }

            List<AiRobotGrayReleaseReq.AiRobotGray> aiRobotGrays = grayReleaseReq.getAiRobotGrays();

            // 校验各灰度版本的grayRatioAfter之和是否等于100
            BigDecimal totalRatio = aiRobotGrays.stream()
                    .map(gray -> StringUtils.isNotBlank(gray.getGrayRatioAfter()) ? new BigDecimal(gray.getGrayRatioAfter()) : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (totalRatio.compareTo(new BigDecimal("100")) != 0) {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "各版本灰度比例之和必须等于100");
            }

            AiRobotBaseInfo aiRobotBaseInfo = getValidRobot(aiRobotId);
            if (isTextRobot(aiRobotBaseInfo)) {
                handleTextGrayRelease(aiRobotBaseInfo, aiRobotGrays);
            } else {
                // 逐条更新机器人版本信息
                for (AiRobotGrayReleaseReq.AiRobotGray aiRobotGray : aiRobotGrays) {
                    // 根据机器人ID和版本号查询版本信息
                    Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
                    versionInfoCondition.and()
                            .andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                            .andEqual(AiRobotVersionInfo::getVersion, aiRobotGray.getVersion());
                    AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
                    if (aiRobotVersionInfo == null) {
                        log.warn("机器人灰度：版本信息不存在，aiRobotId={}, version={}", aiRobotId, aiRobotGray.getVersion());
                        continue;
                    }

                    // 更新灰度比例、状态、描述(不走审批调整后的比率直接赋值给调整前比例)
                    aiRobotVersionInfo.setGrayRatioBefore(StringUtils.isNotBlank(aiRobotGray.getGrayRatioAfter()) ? new BigDecimal(aiRobotGray.getGrayRatioAfter()) : null);
                    aiRobotVersionInfo.setGrayRatioAfter(StringUtils.isNotBlank(aiRobotGray.getGrayRatioAfter()) ? new BigDecimal(aiRobotGray.getGrayRatioAfter()) : null);
                    if (aiRobotGray.getStatus() != null) {
                        aiRobotVersionInfo.setStatus(aiRobotGray.getStatus());
                    }
                    if (StringUtils.isNotBlank(aiRobotGray.getDescription())) {
                        aiRobotVersionInfo.setDescription(aiRobotGray.getDescription());
                    }
                    aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
                    aiRobotVersionInfo.setUpdatedAt(new Date());

                    aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
                    log.info("机器人灰度：更新版本信息成功，aiRobotId={}, version={}, status={}", aiRobotId, aiRobotGray.getVersion(), aiRobotGray.getStatus());
                }
            }
        } catch (CjjClientException e) {
            log.warn("机器人灰度参数校验失败:{}", e.getMessage());
            return ResultDto.fail(CODE_FAIL, e.getMessage());
        } catch (Exception e) {
            log.error("机器人灰度失败:{}", e.getMessage());
            return ResultDto.fail(CODE_FAIL, "机器人灰度比例修改失败");
        }
        return new ResultDto<>();
    }


    /**
     * 机器人版本上线
     * <p>
     * 将指定版本上线：把当前版本的调整后比例设置为100，审批通过后状态更新为生效中；
     * 将其他版本的调整前比例设置为0，审批通过后状态更新为已下线。
     * </p>
     *
     * @param aiRobotId 机器人ID
     * @param version   需要上线的版本号
     * @return ResultDto<Void> 操作结果，成功返回空结果，失败返回错误信息和错误码
     */
    public ResultDto<Void> aiRobotCallVersionOnline(String aiRobotId, Integer version) {
        try {
            List<AiRobotBpmLog>  data = aiRobotBpmLogMapper.selectApprovingByAiRobotId(aiRobotId);
            if (data != null && !data.isEmpty()) {
                log.warn("机器人版本上线：当前机器人有审批进行中，请等待审批完成，aiRobotId={}", aiRobotId);
                return ResultDto.fail(ResultDto.CODE_FAIL, "当前机器人有审批进行中，请等待审批完成");
            }
            // 1. 根据机器人ID查询版本表所有此机器人的版本信息
            Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
            condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            List<AiRobotVersionInfo> allVersions = aiRobotVersionInfoMapper.findAllByCondition(condition);

            if (CollectionUtils.isEmpty(allVersions)) {
                log.warn("机器人版本上线：未查询到版本信息，aiRobotId={}", aiRobotId);
                return ResultDto.fail(CODE_FAIL, "未查询到机器人版本信息");
            }

            String operatorId = ParameterThreadLocal.getUid();
            Date now = new Date();

            // 发起审批BPM 审批通过后对其他版本做下线处理，该版本灰度前比例调整成灰度后的比例100%
            Condition<AiRobotBaseInfo> conditions = new Condition<>(AiRobotBaseInfo.class);
            conditions.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId)
                    .andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(conditions);
            if (isTextRobot(aiRobotBaseInfo)) {
                handleTextOnline(aiRobotId, version, aiRobotBaseInfo, allVersions, operatorId, now);

            } else {

                AiRobotVersionInfo currentVersion = null;
                AiRobotBpmVersionInfo oldVersion = null;
                String onlineDescription = null;
                List<Integer> versions = new ArrayList<>();
                versions.add(version);

                // 发起BPM审批 审批通过后 更新各个版本灰度数据以及状态
                for (AiRobotVersionInfo versionInfo : allVersions) {
                    if (AiRobotVersionStatus.EFFECTIVE.getCode().equals(versionInfo.getStatus())) {
                        oldVersion = createBpmInfo(aiRobotBaseInfo, versionInfo);
                    }

                    if (versionInfo.getVersion().equals(version)) {
                        // 2. 当前上线版本：调整后比例修改为100，状态更新为生效中
                        onlineDescription = versionInfo.getOnlineDescription();
                        versionInfo.setGrayRatioAfter(new BigDecimal("100"));
                        currentVersion = versionInfo;
                    } else {
                        // 3. 其他所有版本：调整前比例修改为0，状态更新为已下线 (初始化、测试中不变)
                        if (AiRobotVersionStatus.INIT.getCode().equals(versionInfo.getStatus()) || AiRobotVersionStatus.IN_TEST.getCode().equals(versionInfo.getStatus())) {
                            continue;
                        }
                        versions.add(versionInfo.getVersion());
                    }
                    versionInfo.setUpdatedBy(operatorId);
                    versionInfo.setUpdatedAt(now);
                    aiRobotVersionInfoMapper.updateByPrimaryKey(versionInfo);
                    log.info("机器人版本上线：更新版本信息，aiRobotId={}, version={}, status={}", aiRobotId, versionInfo.getVersion(), versionInfo.getStatus());
                }

                String operateInfo = aiRobotBaseInfo.getName() + "版本" + version + "上线";

                AiRobotBpmVersionInfo newVersion = createBpmInfo(aiRobotBaseInfo, currentVersion);

                // 查测试报告
                Condition<AibotTaskTestReport> reportConditions = new Condition<>(AibotTaskTestReport.class);
                reportConditions.and().andEqual(AibotTaskTestReport::getAiRobotId, aiRobotId)
                        .andEqual(AibotTaskTestReport::getAiRobotVersion, currentVersion.getVersion());
                List<AibotTaskTestReport> aibotTaskTestReport = aibotTaskTestReportMapper.findAllByConditionHints(reportConditions, new Hints<>().addSort("created_at", Direction.DESC));
                String testReport = aibotTaskTestReport.get(0).getTestReport();

                // 发起BPM审批
                startBpmApprove(aiRobotId, onlineDescription, operateInfo, AiRobotBpmType.online.getCode(), newVersion, oldVersion, testReport, versions);
            }
        } catch (Exception e) {
            log.error("机器人版本上线失败，aiRobotId={}, version={}, error={}", aiRobotId, version, e.getMessage());
            return ResultDto.fail(CODE_FAIL, "机器人版本上线失败");
        }
        return new ResultDto<>(ResultDto.CODE_SUCCESS, "提交成功");
    }

    /**
     * 机器人版本下线处理
     * <p>
     * 根据请求参数对指定机器人的多个版本进行灰度配置调整和下线处理。
     * 方法会校验各版本灰度比例之和是否等于100，然后更新各版本的灰度比例、状态和描述信息。
     * 预留了BPM审批流程接口，用于审批通过后执行版本下线和比例调整。
     * </p>
     *
     * @param req 机器人下线请求对象，包含：
     *            - aiRobotId: 机器人ID
     *            - version: 当前要下线的版本号
     *            - aiRobotGrays: 需要调整的灰度版本列表，每个元素包含版本号、灰度比例、状态和描述
     * @return ResultDto<Void> 操作结果，成功返回null，失败返回错误信息和错误码
     */
    public ResultDto<Void> aiRobotCallVersionOffline(AiRobotCallOfflineReq req) {
        List<AiRobotCallOfflineReq.AiRobotGray> aiRobotGrays = req.getAiRobotGrays();
        String aiRobotId = req.getAiRobotId();
        Integer version = req.getVersion();
        List<AiRobotBpmLog>  data = aiRobotBpmLogMapper.selectApprovingByAiRobotId(aiRobotId);
        if (data != null && !data.isEmpty()) {
            log.warn("机器人版本上线：当前机器人有审批进行中，请等待审批完成，aiRobotId={}", aiRobotId);
            return ResultDto.fail(ResultDto.CODE_FAIL, "当前机器人有审批进行中，请等待审批完成");
        }
        try {

            // 校验各灰度版本的grayRatioAfter之和是否等于100
            BigDecimal totalRatio = aiRobotGrays.stream()
                    .map(gray -> StringUtils.isNotBlank(gray.getGrayRatioAfter()) ? new BigDecimal(gray.getGrayRatioAfter()) : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (totalRatio.compareTo(new BigDecimal("100")) != 0) {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "各版本灰度比例之和必须等于100");
            }

            Condition<AiRobotBaseInfo> conditions = new Condition<>(AiRobotBaseInfo.class);
            conditions.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId).andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
            AiRobotBaseInfo aiRobotBaseInfo = aiRobotBaseInfoMapper.findOne(conditions);

            if (isTextRobot(aiRobotBaseInfo)) {
                handleTextOffline(aiRobotBaseInfo, req);
            } else {
                AiRobotVersionInfo currentVersion = null;
                AiRobotBpmVersionInfo oldVersion = null;
                String onlineDescription = "";
                List<Integer> versions = new ArrayList<>();

                // 逐条更新机器人版本信息
                for (AiRobotCallOfflineReq.AiRobotGray aiRobotGray : aiRobotGrays) {
                    versions.add(aiRobotGray.getVersion());
                    // 根据机器人ID和版本号查询版本信息
                    Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
                    versionInfoCondition.and()
                            .andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                            .andEqual(AiRobotVersionInfo::getVersion, aiRobotGray.getVersion()).andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
                    AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);
                    if (aiRobotVersionInfo == null) {
                        log.warn("机器人灰度：版本信息不存在，aiRobotId={}, version={}", aiRobotId, aiRobotGray.getVersion());
                        continue;
                    }

                    if (AiRobotVersionStatus.EFFECTIVE.getCode().equals(aiRobotVersionInfo.getStatus())) {
                        oldVersion = createBpmInfo(aiRobotBaseInfo, aiRobotVersionInfo);
                    }

                    // 更新灰度比例、状态、描述(走审批流程 审批通过后 调整后的比率直接赋值给调整前比例)
                    aiRobotVersionInfo.setGrayRatioAfter(StringUtils.isNotBlank(aiRobotGray.getGrayRatioAfter()) ? new BigDecimal(aiRobotGray.getGrayRatioAfter()) : null);
                    if (aiRobotGray.getStatus() != null) {
                        aiRobotVersionInfo.setStatus(aiRobotGray.getStatus());
                    }
                    if (StringUtils.isNotBlank(aiRobotGray.getDescription())) {
                        aiRobotVersionInfo.setOnlineDescription(aiRobotGray.getDescription());
                    }
                    if (aiRobotVersionInfo.getVersion().equals(version)) {
                        currentVersion = aiRobotVersionInfo;
                        onlineDescription = aiRobotGray.getDescription();

                    }
                    aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
                    aiRobotVersionInfo.setUpdatedAt(new Date());

                    aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
                    log.info("机器人灰度：更新版本信息成功，aiRobotId={}, version={}, status={}", aiRobotId, aiRobotGray.getVersion(), aiRobotGray.getStatus());
                }
                // 发起审批BPM 审批通过后对其他版本做下线处理，该版本下线其他版本赋值调整后的比例
                String operateInfo = aiRobotBaseInfo.getName() + "版本" + version + "下线";

                AiRobotBpmVersionInfo newVersion = createBpmInfo(aiRobotBaseInfo, currentVersion);

                // 查测试报告
                Condition<AibotTaskTestReport> reportConditions = new Condition<>(AibotTaskTestReport.class);
                reportConditions.and().andEqual(AibotTaskTestReport::getAiRobotId, aiRobotId)
                        .andEqual(AibotTaskTestReport::getAiRobotVersion, currentVersion.getVersion());
                List<AibotTaskTestReport> aibotTaskTestReport = aibotTaskTestReportMapper.findAllByConditionHints(reportConditions, new Hints<>().addSort("created_at", Direction.DESC));
                String testReport = aibotTaskTestReport.get(0).getTestReport();

                startBpmApprove(aiRobotId, onlineDescription, operateInfo, AiRobotBpmType.offline.getCode(), newVersion, oldVersion, testReport, versions);
            }
        } catch (Exception e) {
            log.error("机器人版本下线失败，aiRobotId={},version={}, error={}", aiRobotId, version,e.getMessage());
            return ResultDto.fail(CODE_FAIL, "机器人版本下线失败");
        }
        return new ResultDto<>(ResultDto.CODE_SUCCESS, "提交成功");
    }
    /**
     * 创建机器人BPM版本信息对象
     * <p>
     * 根据机器人基础信息和版本信息构建BPM流程所需的版本信息对象。
     * 该方法会复制基础字段，并从JSON字符串中解析角色特点（性格、职业、情绪）和对话规则等复杂配置。
     * </p>
     *
     * @param aiRobotBaseInfo 机器人基础信息对象，包含机器人ID、租户、业务类型等基础数据
     * @param aiRobotVersionInfo 机器人版本信息对象，包含版本配置、音色、智能体配置、角色特点等信息
     * @return AiRobotBpmVersionInfo 返回构建好的BPM版本信息对象，包含所有必要的配置和解析后的角色特点
     */
    public AiRobotBpmVersionInfo createBpmInfo(AiRobotBaseInfo aiRobotBaseInfo, AiRobotVersionInfo aiRobotVersionInfo) {
        AiRobotBpmVersionInfo aiRobotBpmVersionInfo = AiRobotBpmVersionInfo.builder()
                .name(aiRobotBaseInfo.getName())
                .aiRobotId(aiRobotBaseInfo.getAiRobotId())
                .tenant(aiRobotBaseInfo.getTenant())
                .businessType(aiRobotBaseInfo.getBusinessType())
                .scene(aiRobotBaseInfo.getScene())
                .aiRobotTimbreKey(aiRobotVersionInfo.getAiRobotTimbreKey())
                .version(aiRobotVersionInfo.getVersion())
                .description(aiRobotVersionInfo.getDescription())
                .status(aiRobotVersionInfo.getStatus())
                .grayRatioBefore(aiRobotVersionInfo.getGrayRatioBefore())
                .grayRatioAfter(aiRobotVersionInfo.getGrayRatioAfter())
                .agentId(aiRobotVersionInfo.getAgentId())
                .aiRobotDialogueLimit(aiRobotVersionInfo.getAiRobotDialogueLimit())
                .aiRobotSpecialScene(aiRobotVersionInfo.getAiRobotSpecialScene())
                .summaryId(aiRobotVersionInfo.getSummaryId())
                .llmId(aiRobotVersionInfo.getLlmId())
                .platform(aiRobotVersionInfo.getPlatform())
                .userData(aiRobotVersionInfo.getUserData())
                .build();

        // 解析 JSON 字符串
        String aiRobotCharacter = aiRobotVersionInfo.getAiRobotCharacter();
        if(StringUtils.isNotEmpty(aiRobotCharacter)){
            JSONObject aiRobotCharacterJson = JSONObject.parseObject(aiRobotVersionInfo.getAiRobotCharacter());

            // 提取性格personalityType
            String personalityType = aiRobotCharacterJson.getString("personalityType");
            if (StringUtils.isNotEmpty(personalityType)) {
                aiRobotBpmVersionInfo.setPersonalityType(personalityType);
            }

            // 提取职业occupation
            String occupation = aiRobotCharacterJson.getString("occupation");
            if (StringUtils.isNotEmpty(occupation)) {
                aiRobotBpmVersionInfo.setOccupation(occupation);
            }

            // 提取情绪 emotion（嵌套的 JSON 对象）
            String emotion = aiRobotCharacterJson.getString("emotion");
            if (StringUtils.isNotEmpty(emotion)) {
                aiRobotBpmVersionInfo.setEmotion(JSON.parseArray(emotion, Emotion.class));
            }
        }


        // 提取机器人对话规则 robotDialogueRule
        String  robotDialogueRule = aiRobotVersionInfo.getAiRobotDialogueProcess();
        if(StringUtils.isNotEmpty(robotDialogueRule)){
            aiRobotBpmVersionInfo.setRobotDialogueRule(JSON.parseObject(robotDialogueRule, RobotDialogueRule.class));
        }

        // 用户提示词
        aiRobotBpmVersionInfo.setUserPromptInfo(StringUtils.isBlank(aiRobotVersionInfo.getUserPromptInfo())?null:JSON.parseObject(aiRobotVersionInfo.getUserPromptInfo(), UserPromptInfo.class ));
        // 系统提示词
        aiRobotBpmVersionInfo.setSystemPromptInfo(StringUtils.isBlank(aiRobotVersionInfo.getSystemPromptInfo())?null:JSON.parseObject(aiRobotVersionInfo.getSystemPromptInfo(), SystemPromptInfo.class ));

        return aiRobotBpmVersionInfo;
    }

    /**
     * 是灰色要求文本机器人
     *
     * @param req 需求
     * @return boolean
     */
    private boolean isGrayReqTextRobot(AiRobotTestSubmitReq req) {
        if (req.getGrayReleaseReq() == null || StringUtils.isBlank(req.getGrayReleaseReq().getAiRobotId())) {
            return false;
        }
        return isTextRobot(getValidRobot(req.getGrayReleaseReq().getAiRobotId()));
    }

    /**
     * 是文本机器人
     *
     * @param aiRobotVersionInfo AI机器人版本信息
     * @return boolean
     */
    private boolean isTextRobot(AiRobotVersionInfo aiRobotVersionInfo) {
        if (aiRobotVersionInfo == null || StringUtils.isBlank(aiRobotVersionInfo.getAiRobotId())) {
            return false;
        }
        return isTextRobot(getValidRobot(aiRobotVersionInfo.getAiRobotId()));
    }

    /**
     * 是文本机器人
     *
     * @param aiRobotBaseInfo AI机器人基地信息
     * @return boolean
     */
    private boolean isTextRobot(AiRobotBaseInfo aiRobotBaseInfo) {
        return aiRobotBaseInfo != null && AiRobotSceneEnum.TEXT.getCode().equals(aiRobotBaseInfo.getScene());
    }

    /**
     * 买个有效机器人
     *
     * @param aiRobotId 人工智能机器人ID
     * @return {@link AiRobotBaseInfo }
     */
    private AiRobotBaseInfo getValidRobot(String aiRobotId) {
        if (StringUtils.isBlank(aiRobotId)) {
            return null;
        }
        Condition<AiRobotBaseInfo> condition = new Condition<>(AiRobotBaseInfo.class);
        condition.and().andEqual(AiRobotBaseInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotBaseInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        return aiRobotBaseInfoMapper.findOne(condition);
    }

    /**
     * 获取有效机器人版本
     *
     * @param aiRobotId 人工智能机器人ID
     * @param version   版本
     * @return {@link AiRobotVersionInfo }
     */
    private AiRobotVersionInfo getValidRobotVersion(String aiRobotId, Integer version) {
        Condition<AiRobotVersionInfo> condition = new Condition<>(AiRobotVersionInfo.class);
        condition.and().andEqual(AiRobotVersionInfo::getAiRobotId, aiRobotId)
                .andEqual(AiRobotVersionInfo::getVersion, version)
                .andEqual(AiRobotVersionInfo::getIsDeleted, DeletedEnum.VALID.getCode());
        return aiRobotVersionInfoMapper.findOne(condition);
    }

    /**
     * 处理文本：灰色发布
     *
     * @param aiRobotBaseInfo AI机器人基地信息
     * @param aiRobotGrays    AI机器人灰
     */
    private void handleTextGrayRelease(AiRobotBaseInfo aiRobotBaseInfo, List<AiRobotGrayReleaseReq.AiRobotGray> aiRobotGrays) {
        String aiRobotId = aiRobotBaseInfo.getAiRobotId();
        for (AiRobotGrayReleaseReq.AiRobotGray aiRobotGray : aiRobotGrays) {
            AiRobotVersionInfo aiRobotVersionInfo = getValidRobotVersion(aiRobotId, aiRobotGray.getVersion());
            if (aiRobotVersionInfo == null) {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
            }
            BigDecimal grayRatioAfter = StringUtils.isNotBlank(aiRobotGray.getGrayRatioAfter())
                    ? new BigDecimal(aiRobotGray.getGrayRatioAfter()) : null;
            aiRobotVersionInfo.setGrayRatioAfter(grayRatioAfter);
            aiRobotVersionInfo.setGrayRatioBefore(grayRatioAfter);
            if (StringUtils.isNotBlank(aiRobotGray.getDescription())) {
                aiRobotVersionInfo.setOnlineDescription(aiRobotGray.getDescription());
            }
            if (AiRobotVersionStatus.INIT.getCode().equals(aiRobotGray.getStatus())) {
                aiRobotVersionInfo.setStatus(AiRobotVersionStatus.GRAY_RELEASE.getCode());
                if (grayRatioAfter != null && BigDecimal.valueOf(100).compareTo(grayRatioAfter) == 0) {
                    aiRobotVersionInfo.setStatus(AiRobotVersionStatus.EFFECTIVE.getCode());
                    aiRobotBaseInfo.setStatus(AiRobotStatus.ACTIVE.getCode());
                    aiRobotBaseInfo.setUpdatedAt(new Date());
                    aiRobotBaseInfo.setUpdatedBy(ParameterThreadLocal.getUid());
                    aiRobotBaseInfoMapper.updateByPrimaryKey(aiRobotBaseInfo);
                }
            }
            aiRobotVersionInfo.setUpdatedBy(ParameterThreadLocal.getUid());
            aiRobotVersionInfo.setUpdatedAt(new Date());
            aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        }
    }

    /**
     * @param aiRobotId       人工智能机器人ID
     * @param approvalVersion 批准版本
     * @param aiRobotBaseInfo AI机器人基地信息
     * @param allVersions     所有版本信息
     * @param operatorId      操作员ID
     * @param now             现在
     */
    private void handleTextOnline(String aiRobotId, Integer approvalVersion, AiRobotBaseInfo aiRobotBaseInfo,
                                  List<AiRobotVersionInfo> allVersions, String operatorId, Date now) {
        boolean approvalVersionExists = allVersions.stream().anyMatch(versionInfo -> versionInfo.getVersion().equals(approvalVersion));
        if (!approvalVersionExists) {
            throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
        }
        for (AiRobotVersionInfo versionInfo : allVersions) {
            if (versionInfo.getVersion().equals(approvalVersion)) {
                versionInfo.setGrayRatioAfter(new BigDecimal("100"));
                versionInfo.setGrayRatioBefore(new BigDecimal("100"));
                versionInfo.setStatus(AiRobotVersionStatus.EFFECTIVE.getCode());

                aiRobotBaseInfo.setStatus(AiRobotStatus.ACTIVE.getCode());
                aiRobotBaseInfo.setUpdatedBy(operatorId);
                aiRobotBaseInfo.setUpdatedAt(now);
                aiRobotBaseInfoMapper.updateByPrimaryKey(aiRobotBaseInfo);
            } else if (!AiRobotVersionStatus.INIT.getCode().equals(versionInfo.getStatus())
                    && !AiRobotVersionStatus.IN_TEST.getCode().equals(versionInfo.getStatus())) {
                versionInfo.setGrayRatioBefore(BigDecimal.ZERO);
                versionInfo.setGrayRatioAfter(BigDecimal.ZERO);
                versionInfo.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
            } else {
                continue;
            }
            versionInfo.setUpdatedBy(operatorId);
            versionInfo.setUpdatedAt(now);
            aiRobotVersionInfoMapper.updateByPrimaryKey(versionInfo);
            log.info("文本机器人版本上线：更新版本信息，aiRobotId={}, version={}, status={}", aiRobotId, versionInfo.getVersion(), versionInfo.getStatus());
        }
    }

    /**
     * 离线处理文本
     *
     * @param aiRobotBaseInfo 机器人信息
     * @param req             需求
     */
    private void handleTextOffline(AiRobotBaseInfo aiRobotBaseInfo, AiRobotCallOfflineReq req) {
        String operatorId = ParameterThreadLocal.getUid();
        Date now = new Date();
        for (AiRobotCallOfflineReq.AiRobotGray aiRobotGray : req.getAiRobotGrays()) {
            AiRobotVersionInfo aiRobotVersionInfo = getValidRobotVersion(aiRobotBaseInfo.getAiRobotId(), aiRobotGray.getVersion());
            if (aiRobotVersionInfo == null) {
                throw new CjjClientException(ErrorResponseConstant.SYSTEM_ERROR_CODE, "机器人版本数据异常");
            }
            BigDecimal grayRatioAfter = StringUtils.isNotBlank(aiRobotGray.getGrayRatioAfter())
                    ? new BigDecimal(aiRobotGray.getGrayRatioAfter()) : null;
            aiRobotVersionInfo.setGrayRatioAfter(grayRatioAfter);
            aiRobotVersionInfo.setGrayRatioBefore(grayRatioAfter);
            if (StringUtils.isNotBlank(aiRobotGray.getDescription())) {
                aiRobotVersionInfo.setOnlineDescription(aiRobotGray.getDescription());
            }
            if (aiRobotVersionInfo.getVersion().equals(req.getVersion())) {
                aiRobotVersionInfo.setStatus(AiRobotVersionStatus.OFFLINE.getCode());
            }
            aiRobotVersionInfo.setUpdatedBy(operatorId);
            aiRobotVersionInfo.setUpdatedAt(now);
            aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
            log.info("文本机器人版本下线：更新版本信息成功，aiRobotId={}, version={}, status={}",
                    aiRobotBaseInfo.getAiRobotId(), aiRobotGray.getVersion(), aiRobotVersionInfo.getStatus());
        }
    }

    /**
     * 查询外呼机器人测试模板数据
     * 根据租户和场景从配置中获取对应的测试模板列表
     *
     * @param req 外呼机器人测试模板请求参数，包含租户（业务线）和场景信息
     *            - tenant: 租户（业务线），不能为空
     *            - scene: 场景（1：陪练 2：外呼），不能为空
     * @return ResultDto<List<String>> 返回测试模板列表数据
     *         - data: 测试模板字符串列表，key 为"tenant_scene"格式
     *         - code: 200 表示成功，-1 表示失败
     *         - message: 成功或失败的描述信息
     */
    public ResultDto<List<AiRobotTestTemplateResp>>  queryAiRobotTestReport(AiRobotCallTestTemplateReq req) {
        List<AiRobotTestTemplateResp> aiRobotTestTemplateResps = new ArrayList<>();
        // 获取历史测试报告数据
        // 构造查询条件，根据AI机器人ID和版本号查询测试报告
        Condition<AibotTaskTestReport> conditions = new Condition<>(AibotTaskTestReport.class);
        conditions.and().andEqual(AibotTaskTestReport::getAiRobotId, req.getAiRobotId());
        conditions.and().andEqual(AibotTaskTestReport::getAiRobotVersion, req.getVersion());

        List<AibotTaskTestReport> aibotTaskTestReports = aibotTaskTestReportMapper.findAllByConditionHints(conditions, new Hints<>().addSort("created_at", Direction.DESC));
        //返回最后一条记录
        AibotTaskTestReport aibotTaskTestReport = aibotTaskTestReports.get(0);
        String testReport =aibotTaskTestReport.getTestReport();
        aiRobotTestTemplateResps = JSON.parseArray(testReport, AiRobotTestTemplateResp.class);
        return ResultDto.success(aiRobotTestTemplateResps);
    }
    /**
     * 机器人版本状态变更
     * <p>
     * 根据请求参数中的机器人ID和版本号，将指定版本的状态更新为测试中（IN_TEST）。
     * </p>
     *
     * @param req 机器人状态变更请求对象，包含：
     *            - aiRobotId: 机器人ID
     *            - version: 版本号
     * @return ResultDto<Void> 操作结果，成功返回空结果；失败时抛出异常
     */
    public ResultDto<Void> aiRobotCallVersionChangeStatus(AiRobotCallStatusChangeReq req) {
        // 根据机器人ID和版本号查询版本信息
        Condition<AiRobotVersionInfo> versionInfoCondition = new Condition<>(AiRobotVersionInfo.class);
        versionInfoCondition.and()
                .andEqual(AiRobotVersionInfo::getAiRobotId, req.getAiRobotId())
                .andEqual(AiRobotVersionInfo::getVersion, req.getVersion());
        AiRobotVersionInfo aiRobotVersionInfo = aiRobotVersionInfoMapper.findOne(versionInfoCondition);

        aiRobotVersionInfo.setStatus(AiRobotVersionStatus.IN_TEST.getCode());
        aiRobotVersionInfoMapper.updateByPrimaryKey(aiRobotVersionInfo);
        return ResultDto.success(null);
    }
}
