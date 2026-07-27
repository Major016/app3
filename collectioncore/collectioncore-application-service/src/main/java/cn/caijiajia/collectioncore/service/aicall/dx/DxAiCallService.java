package cn.caijiajia.collectioncore.service.aicall.dx;

import cn.caijiajia.bizoperationconf.common.Resp.factory.plan.PlanListCanvasResp;
import cn.caijiajia.bizoperationconf.common.canvas.plan.resp.CanvasBaseDataResp;
import cn.caijiajia.bizoperationconf.common.domain.dto.PlanQueryDTO;
import cn.caijiajia.bizoperationconf.feign.BizoperationconfFeignClient;
import cn.caijiajia.bizoperationconf.feign.CanvasBaseFeignClient;
import cn.caijiajia.cloud.service.oss.api.OssService;
import cn.caijiajia.collectioncore.common.req.AiCallCancelRequest;
import cn.caijiajia.collectioncore.common.req.ChatLog;
import cn.caijiajia.collectioncore.common.req.DxAiCallTaskParamPushRequest;
import cn.caijiajia.collectioncore.common.req.DxAiCallTaskPushRequest;
import cn.caijiajia.collectioncore.common.req.DxCallbackMessageCoreReq;
import cn.caijiajia.collectioncore.common.req.DxQueryTemplateReq;
import cn.caijiajia.collectioncore.common.resp.AiCallCancelResp;
import cn.caijiajia.collectioncore.common.resp.AiCallChatLogResp;
import cn.caijiajia.collectioncore.common.resp.CallDetail;
import cn.caijiajia.collectioncore.common.resp.DxQueryTemplateResp;
import cn.caijiajia.collectioncore.common.resp.ResultDto;
import cn.caijiajia.collectioncore.common.vo.CancelRequest;
import cn.caijiajia.collectioncore.config.configuration.Configs;
import cn.caijiajia.collectioncore.config.structmap.DxAiCallTaskLogStructMapper;
import cn.caijiajia.collectioncore.config.structmap.dxaicall.DxAiCallChatLogStructMapper;
import cn.caijiajia.collectioncore.domain.enums.AiCallStopStatus;
import cn.caijiajia.collectioncore.domain.enums.AiCallTenantEnum;
import cn.caijiajia.collectioncore.domain.enums.CallStatus;
import cn.caijiajia.collectioncore.domain.enums.ExecStatus;
import cn.caijiajia.collectioncore.domain.enums.StatusDetail;
import cn.caijiajia.collectioncore.domain.exception.CjjClientException;
import cn.caijiajia.collectioncore.domain.exception.ErrorResponseConstant;
import cn.caijiajia.collectioncore.infrastructure.repository.mapper.AiCallStopRecordMapper;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallStopRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.AiCallTemplate;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallChatLog;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallRecord;
import cn.caijiajia.collectioncore.infrastructure.repository.pojo.aicall.dx.DxAiCallTaskLog;
import cn.caijiajia.collectioncore.repository.AiCallTemplateBORepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallChatLogRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallRecordRepository;
import cn.caijiajia.collectioncore.repository.dxaicall.DxAiCallTaskLogRepository;
import cn.caijiajia.collectioncore.service.aicall.CollectionCoreService;
import cn.caijiajia.collectioncore.service.supplier.client.JieTongSupplierClient;
import cn.caijiajia.collectioncore.util.ConnectRateExtendInfoHelper;
import cn.caijiajia.collectioncore.util.DateUtils;
import cn.caijiajia.collectioncore.util.MessageCenterAesUtils;
import cn.caijiajia.collectionengine.feignCilent.CollectionengineFeignClient;
import cn.caijiajia.collectionengine.req.RunBizFlowReq;
import cn.caijiajia.collectionengine.resp.RunBizFlowResp;
import cn.caijiajia.rabbitmq.utils.CollectionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.common.collect.Lists;
import lombok.extern.slf4j.Slf4j;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.EnumUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * DxAiCallService
 *
 * @author liuxiang2640
 * @date 2024/09/04
 */
@Slf4j
@Service
public class DxAiCallService {

    @Autowired
    private DxAiCallChatLogRepository dxAiCallChatLogRepository;

    @Autowired
    private DxAiCallRecordRepository dxAiCallRecordRepository;

    @Autowired
    private Configs configs;

    @Autowired
    private OssService ossService;

    @Value("${collection.oss.bucketName}")
    private String bucketName;
    @Resource
    private DxAiCallTaskLogRepository dxAiCallTaskLogRepository;
    @Resource
    private DxAiCallTaskLogStructMapper dxAiCallTaskLogStructMapper;
    @Resource
    private CollectionengineFeignClient collectionengineFeignClient;
    @Autowired
    private BizoperationconfFeignClient bizoperationconfFeignClient;
    @Resource
    private CollectionCoreService collectionCoreService;
    @Autowired
    private CanvasBaseFeignClient canvasBaseFeignClient;
    @Autowired
    private AiCallStopRecordMapper aiCallStopRecordMapper;
    @Autowired
    private AiCallTemplateBORepository aiCallTemplateBORepository;
    @Autowired
    private JieTongSupplierClient jieTongSupplierClient;
    @Autowired
    private DxAiCallChatLogStructMapper dxAiCallChatLogStructMapper;

    @Autowired
    private ConnectRateExtendInfoHelper connectRateExtendInfoHelper;

    private static final List<Integer> disconnDesc7 = Lists.newArrayList(1, 12, 14, 15, 17, 22, 23, 24, 26);
    private static final List<Integer> disconnDesc3 = Lists.newArrayList(4, 8, 16);
    private static final List<Integer> disconnDesc5 = Lists.newArrayList(5, 20, 21);
    private static final List<Integer> disconnDesc14 = Lists.newArrayList(10, 11, 19, 25);
    //电销ai外呼经营计划工厂code
    private static final String DXAICALL_FACTORY_PLANCODE = "dxAICall";

    /**
     * 落地电销AI外呼任务
     * 执行电销AI外呼经营计划
     *
     * @param request 任务推送数据
     * @return {@link Map }<{@link String },{@link String }>
     */
    public Map<String,String> dxAiCallTaskReceive(DxAiCallTaskPushRequest request) {
        Map<String,String> responseBody = new HashMap<>();
        responseBody.put("msgId", UUID.randomUUID().toString());

        //1、幂等校验
        String batchCode = request.getBatchCode();
        //2、落地外呼任务
        String batchInfo = JSON.toJSONString(dxAiCallTaskLogStructMapper.mapAiSmsCallbackLogs(request));
        String bizPlanCode = request.getTemplateCode();
        String bizPlanName = request.getTemplateName();

        CanvasBaseDataResp dataResp = canvasBaseFeignClient.getCanvasBase(bizPlanCode);
        log.info("dataResp,{}", JSON.toJSONString(dataResp));
        if (dataResp == null || dataResp.getCanvasBaseDataBo() == null || !DXAICALL_FACTORY_PLANCODE.equals(dataResp.getCanvasBaseDataBo().getPlatformCode()) || !"ONLINE".equals(dataResp.getCanvasBaseDataBo().getPlanStatus())) {
            responseBody.put("code",ErrorResponseConstant.DX_AI_CALL_ERROR_CODE_1);
            responseBody.put("desc",String.format(ErrorResponseConstant.DX_AI_CALL_ERROR_CODE_1_MSG, bizPlanCode));
            return responseBody;
        }

        List<DxAiCallTaskLog> taskList = request.getListInfo().stream().map(task ->
                {
                    try {
                        return DxAiCallTaskLog.builder().batchCode(batchCode)
                                .batchInfo(batchInfo)
                                .bizPlanCode(bizPlanCode)
                                .bizPlanName(bizPlanName)
                                .orderId(task.getOrderId())
                                .uid(task.getUid())
                                .cusName(task.getVarData() != null ? (String) JSON.parseObject(task.getVarData()).get("cus_name") : "")
                                .phone(MessageCenterAesUtils.decrypt(task.getMobile(), configs.getAiCallConfig().getPhoneAesKey().getBytes(StandardCharsets.UTF_8)))
                                .varData(task.getVarData()).build();
                    } catch (Exception e) {
                        log.warn("orderId,{}名单的手机号密文{}解密失败", task.getOrderId(), task.getMobile(), e);
                        throw new RuntimeException("orderId为" + task.getOrderId() + "对应手机号密文" + task.getMobile() + "解密失败");
                    }
                }
        ).collect(Collectors.toList());
        dxAiCallTaskLogRepository.saveList(taskList);
        //3、执行电销AI外呼经营计划
        List<RunBizFlowReq> runBizFlowReqs = taskList.stream().map(task -> {
                    Map facts = new HashMap();
                    if (StringUtils.isNotBlank(task.getVarData())) {
                        facts = JSON.parseObject(task.getVarData(), Map.class);
                    }
                    facts.put("orderId", task.getOrderId());
                    facts.put("uid", task.getUid());
                    facts.put("phone", task.getPhone());
                    facts.put("current_time", new Date());
                    // REQ-34649：透传电销线路接通率（dx_line_callanswer_rate_off / _1h）
                    connectRateExtendInfoHelper.putDxRates(facts);
                    return RunBizFlowReq.builder()
                            .bizKey(task.getBizPlanCode())
                            .facts(facts)
                            .bizSerial(task.getOrderId())
                            .tenant(AiCallTenantEnum.DX.name())
                            .uid(task.getUid())
                            .build();
                }
        ).collect(Collectors.toList());
        runBizFlowReqs.forEach(runBizFlowReq -> {
            log.info("collectionengineFeignClient.runBizFlow,runBizFlowReq,{} ", JSON.toJSONString(runBizFlowReq));
            RunBizFlowResp runBizFlowResp = collectionengineFeignClient.runBizFlow(runBizFlowReq);
            log.info("collectionengineFeignClient.runBizFlow,runBizFlowResp,{} ", JSON.toJSONString(runBizFlowResp));
        });
        responseBody.put("code","200");
        responseBody.put("desc","调用接口成功");
        return responseBody;

    }

    /**
     * 获取ai外呼聊天记录
     * 排序：按通话开始时间正序
     *
     * @param callSerial 呼叫流水号
     * @return {@link List }<{@link AiCallChatLogResp }>
     */
    public List<AiCallChatLogResp> getChatLogByCallSerial(String callSerial) {
        return dxAiCallChatLogStructMapper.mapAiCallChatLogListResp(dxAiCallChatLogRepository.getByCallSerial(callSerial));
    }

    /**
     * 下载录音
     *
     * @param bizSerial   外呼任务流水号
     * @param id          外呼记录主键
     * @param recordUrl   供应商录音地址
     * @param callSerial  外呼流水号
     * @param channelCode 供应商code
     * @return 录音下载到数禾oss桶地址
     */
    public String dxUpLoadSoundRecord(String bizSerial, Long id, String recordUrl, String callSerial, String channelCode) {
        String recordLocalUrl = "";
        if (StringUtils.isBlank(recordUrl)) {
            log.info("bizSerial,{}录音地址为空，无需下载", bizSerial);
            return recordLocalUrl;
        }
        recordLocalUrl = collectionCoreService.downLoadSoundToOss(callSerial, channelCode, recordUrl, "dxaiCall");
        if (StringUtils.isNotBlank(recordLocalUrl)) {
            DxAiCallRecord updateRecord = new DxAiCallRecord();
            updateRecord.setId(id);
            updateRecord.setRecordLocalUrl(recordLocalUrl);
            dxAiCallRecordRepository.updateByPrimaryKey(updateRecord);
        }
        return recordLocalUrl;
    }

    /**
     * 下载电销Ai外呼录音
     *
     * @param path     路径
     * @param response 响应
     */
    public void downLoadDxAiCallAudio(String path, HttpServletResponse response) {
        if (StringUtils.isBlank(path)) {
            return;
        }
        try (InputStream inputStream = ossService.downloadFile(bucketName, path);
             OutputStream out = response.getOutputStream()) {
            byte[] bytes = IOUtils.toByteArray(inputStream);
            response.reset();
            response.setContentType("application/octet-stream; charset=utf-8");
            response.setHeader("Content-Disposition", "attachment;;filename=" + URLEncoder.encode("soundRecord.wav", "UTF-8"));
            out.write(bytes);
            out.flush();
        } catch (IOException e) {
            log.error("下载电销ai外呼录音异常", e);
            throw new CjjClientException(ErrorResponseConstant.SOUND_RECORD_DOWN_LOAD_EXCEPTION_CODE, ErrorResponseConstant.SOUND_RECORD_DOWN_LOAD_EXCEPTION_MSG);
        }
    }

    /**
     * 更新任务参数
     *
     * @param request 请求参数
     * @throws Exception 号码解密异常
     */
    public void dxAiCallTaskParamReceive(DxAiCallTaskParamPushRequest request) throws Exception {
        //1、解密
        String jsonDataPlaintext = MessageCenterAesUtils.decrypt(request.getJsonData(), configs.getAiCallConfig().getJsonDataAesKey());
        log.info("jsonDataPlaintext,{}", jsonDataPlaintext);
        if (StringUtils.isBlank(jsonDataPlaintext)) {
            log.warn("电销ai外呼任务参数更新解密内容为空");
            return;
        }
        //2、更新任务参数
        DxAiCallTaskParamPushRequest.JsonData jsonData = JSON.parseObject(jsonDataPlaintext, DxAiCallTaskParamPushRequest.JsonData.class);
        if (jsonData == null || StringUtils.isBlank(jsonData.getOrderId()) || jsonData.getDataItem() == null) {
            log.warn("电销ai外呼任务参数更新解密内容必要字段缺失");
            return;
        }
        DxAiCallTaskLog dxAiCallTaskLog = dxAiCallTaskLogRepository.getByOrderId(jsonData.getOrderId());
        if (dxAiCallTaskLog == null) {
            log.warn("电销ai外呼任务参数更新通过orderId,{}未能找到任务流水", jsonData.getOrderId());
            return;
        }
        Map newParams = jsonData.getDataItem();
        if (StringUtils.isNotBlank(dxAiCallTaskLog.getVarData())) {
            //拿到旧的的参数值
            newParams = JSON.parseObject(dxAiCallTaskLog.getVarData(), Map.class);
            //新值覆盖旧值
            newParams.putAll(jsonData.getDataItem());
        }

        DxAiCallTaskLog updateRecord = new DxAiCallTaskLog();
        updateRecord.setId(dxAiCallTaskLog.getId());
        updateRecord.setVarData(JSON.toJSONString(newParams));
        dxAiCallTaskLogRepository.updateById(updateRecord);
    }


    /**
     * 查询模板列表
     * 该方法用于查询已上线的经营计划模板，通过Feign客户端调用业务操作配置服务
     *
     * @param req 查询请求对象，目前未使用但保留以支持未来的扩展性
     * @return 返回一个列表，包含查询到的经营计划模板响应对象
     */
    public List<DxQueryTemplateResp> queryTemplateList(DxQueryTemplateReq req) {
        try {
            PlanQueryDTO planQueryDTO = new PlanQueryDTO();
            planQueryDTO.setPlatformCode("dxAICall");
            planQueryDTO.setCurrentPage(1);
            planQueryDTO.setPageSize(configs.getAiCallConfig().getDxPageSize());
            planQueryDTO.setOnlineAndOrunFlag(1);
            PlanListCanvasResp planListCanvasResp = bizoperationconfFeignClient.planVersionList(planQueryDTO);
            if (Objects.isNull(planListCanvasResp) || CollectionUtils.isEmpty(planListCanvasResp.getData())) {
                return Lists.newArrayList();
            }
            return planListCanvasResp.getData().stream().map(
                    item -> DxQueryTemplateResp.builder().code(item.getBusinessKey()).desc(item.getPlanName()).build()).collect(Collectors.toList());
        } catch (Exception e) {
            log.warn("查询已上线的经营计划异常", e);
        }
        return Lists.newArrayList();
    }

    /**
     * 回调通知中心的方法
     * 该方法用于处理消息的核心回调逻辑，包括订单ID、第三方呼叫ID、状态、手机号码加密、通话时长、录音URL以及相关时间点的转换
     *
     * @param dxAiCallRecord 电销外呼记录
     * @param chatLogs       asr
     */
    public void callbackMessageCore(String recordLocalUrl, DxAiCallRecord dxAiCallRecord, List<ChatLog> chatLogs) {
        DxAiCallRecord updateRecord = new DxAiCallRecord();
        updateRecord.setId(dxAiCallRecord.getId());
        try {
            DxCallbackMessageCoreReq callbackMessageCoreReq = buildReq(recordLocalUrl, dxAiCallRecord, chatLogs);
            boolean invokeSuccess = invokeMessageCenter(callbackMessageCoreReq);
            updateRecord.setCallBackMessageCenter(invokeSuccess ? 1 : 2);
        } catch (Exception e) {
            log.warn("回调通知中心异常，bizSerial,{}", dxAiCallRecord.getBizSerial(), e);
            updateRecord.setCallBackMessageCenter(2);
        }
        log.info("回调更新状态:{}", JSON.toJSONString(updateRecord));
        dxAiCallRecordRepository.updateByPrimaryKey(updateRecord);
    }

    /**
     * 组装通知中心回调参数
     *
     * @param recordLocalUrl 录音地址
     * @param dxAiCallRecord 外呼任务流水
     * @param chatLogs       外呼asr
     * @return 回调状态
     * @throws Exception 加密异常
     */
    private DxCallbackMessageCoreReq buildReq(String recordLocalUrl, DxAiCallRecord dxAiCallRecord, List<ChatLog> chatLogs) throws Exception {
        DxCallbackMessageCoreReq callbackMessageCoreReq = new DxCallbackMessageCoreReq();
        callbackMessageCoreReq.setOrderId(dxAiCallRecord.getOrderId());
        callbackMessageCoreReq.setThirdCallId(StringUtils.isNotBlank(dxAiCallRecord.getCallSerial()) ? dxAiCallRecord.getCallSerial() : dxAiCallRecord.getBizSerial());
        //状态映射
        callbackMessageCoreReq.setStatus(buildMessageCoreStatus(dxAiCallRecord.getStatusDetail(), dxAiCallRecord.getAnswerStatus()));
        callbackMessageCoreReq.setMobile(MessageCenterAesUtils.encrypt(dxAiCallRecord.getMobile(), configs.getAiCallConfig().getPhoneAesKey().getBytes(StandardCharsets.UTF_8)));
        //转换为秒
        callbackMessageCoreReq.setDuration(collectionCoreService.durationToSecond(dxAiCallRecord.getDuration()));
        callbackMessageCoreReq.setFullAudioUrl(StringUtils.isNotBlank(recordLocalUrl) ? recordLocalUrl : null);
        callbackMessageCoreReq.setDialAt(dxAiCallRecord.getCallTime() != null ? DateUtils.convert2Str(dxAiCallRecord.getCallTime(), DateUtils.YMDHMS2) : "");
        callbackMessageCoreReq.setConnectedAt(dxAiCallRecord.getAnswerTime() != null ? DateUtils.convert2Str(dxAiCallRecord.getAnswerTime(), DateUtils.YMDHMS2) : null);
        callbackMessageCoreReq.setHangupAt(dxAiCallRecord.getHangupTime() != null ? DateUtils.convert2Str(dxAiCallRecord.getHangupTime(), DateUtils.YMDHMS2) : null);
        //未接通原因转换
        callbackMessageCoreReq.setDisconnDesc("4".equals(callbackMessageCoreReq.getStatus()) ? buildMessageCoreDisconnDesc(dxAiCallRecord.getStatusDetail(), dxAiCallRecord.getAnswerStatus()) : null);
        callbackMessageCoreReq.setWorResult(dxAiCallRecord.getCommunicationResult());
        callbackMessageCoreReq.setThirdWorResult(dxAiCallRecord.getCommunicationResult());
        //挂断方未接通代表机器人挂断
        callbackMessageCoreReq.setHangupBy("2");
        //接通时设置交互次数&外呼文本
        if ("3".equals(callbackMessageCoreReq.getStatus())) {
            boolean isShuheChannel = StringUtils.isNotBlank(dxAiCallRecord.getChannelCode())
                    && dxAiCallRecord.getChannelCode().startsWith("shuhe");
            if (isShuheChannel) {
                // 自研渠道：交互次数直接按 role="C" 的条数计算
                callbackMessageCoreReq.setInteractNum(getInterActNumForShuhe(chatLogs));
                // 自研渠道：按 conversationId 分组构建外呼文本
                callbackMessageCoreReq.setCallDetail(buildCallDetailForShuhe(chatLogs));
            } else {
                //交互次数
                callbackMessageCoreReq.setInteractNum(getInterActNum(chatLogs));
                //外呼文本
                callbackMessageCoreReq.setCallDetail(buildCallDetail(chatLogs));
            }
            //最后一句话是机器人回答的并且包含再见了为机器人挂断 其它的都是人工
            if (CollectionUtils.isNotEmpty(chatLogs)) {
                List<ChatLog> chatLogList = chatLogs.stream().sorted(Comparator.comparing(ChatLog::getBeginTime).reversed()).collect(Collectors.toList());
                if (!("R".equals(chatLogList.get(0).getRole()) && chatLogList.get(0).getContent().contains("再见"))) {
                    callbackMessageCoreReq.setHangupBy("1");
                }
            }
        }
        return callbackMessageCoreReq;
    }

    /**
     * 计算交互次数算法; 遍历chatLog 产品要求，只要R后面有C，就算一轮
     * @param chatLogs 供应商排好序的asr文本
     * @return 交互次数
     */
    private Integer getInterActNum(List<ChatLog> chatLogs) {
        if (CollectionUtils.isEmpty(chatLogs)) {
            return 0;
        }
        int interActNum = 0;
        for (int i = 0; i < chatLogs.size(); i++) {
            if ("R".equals(chatLogs.get(i).getRole())) {
                int j=i+1;
                while (j < chatLogs.size()) {
                    ChatLog chatLog = chatLogs.get(j);
                    if ("C".equals(chatLog.getRole())){
                        interActNum++;
                        break;
                    }else {
                        j++;
                    }
                }
            }
        }
        return interActNum;
    }

    /**
     * 自研渠道交互次数计算：直接按 role="C" 的条数计算
     *
     * @param chatLogs 对话日志列表
     * @return 交互次数
     */
    private Integer getInterActNumForShuhe(List<ChatLog> chatLogs) {
        if (CollectionUtils.isEmpty(chatLogs)) {
            return 0;
        }
        return (int) chatLogs.stream().filter(log -> "C".equals(log.getRole())).count();
    }

    /**
     * 自研渠道构建外呼文本
     * 按 beginTime 正序排列后遍历：
     * - 遇到 role="R"（机器人）时开启新一轮对话
     * - 遇到 role="C"（客户）且当前轮已有客户发言时，也开启新一轮（保留多条客户发言）
     * 兼容单个轮次中只有机器人或只有客户发言的情况
     *
     * @param callChatLogList 通话日志列表
     * @return 包含各轮次对话详情的JSON字符串，如果输入列表为空则返回null
     */
    public String buildCallDetailForShuhe(List<ChatLog> callChatLogList) {
        if (CollectionUtils.isEmpty(callChatLogList)) {
            return null;
        }
        log.info("自研渠道电销文本回调callChatLogList:{}", JSON.toJSONString(callChatLogList));
        // 按 beginTime 正序排列
        List<ChatLog> sorted = callChatLogList.stream()
                .sorted(Comparator.comparing(ChatLog::getBeginTime))
                .collect(Collectors.toList());
        List<CallDetail> callDetails = new ArrayList<>();
        CallDetail currentCallDetail = null;
        for (ChatLog item : sorted) {
            if ("R".equals(item.getRole())) {
                // 遇到机器人发言，开启新一轮
                if (currentCallDetail != null) {
                    callDetails.add(currentCallDetail);
                }
                currentCallDetail = new CallDetail();
                currentCallDetail.setAi(item.getContent());
            } else {
                // 当前轮为空，或当前轮客户发言已有值时，开启新一轮（避免覆盖已有客户发言）
                if (currentCallDetail == null || currentCallDetail.getCust() != null) {
                    if (currentCallDetail != null) {
                        callDetails.add(currentCallDetail);
                    }
                    currentCallDetail = new CallDetail();
                }
                currentCallDetail.setCust(item.getContent());
            }
        }
        // 将最后一轮加入结果
        if (currentCallDetail != null) {
            callDetails.add(currentCallDetail);
        }
        return JSON.toJSONString(callDetails);
    }

    /**
     * 调用通知中心回调接口
     *
     * @param callbackMessageCoreReq req
     * @return 调用状态
     * @throws IOException IO异常
     */
    private boolean invokeMessageCenter(DxCallbackMessageCoreReq callbackMessageCoreReq) throws IOException {
        boolean invokeStatus = false;
        //回调通知中心
        log.info("回调通知中心req:{}", JSON.toJSONString(callbackMessageCoreReq));
        OkHttpClient okHttpClient = new OkHttpClient().newBuilder()
                .readTimeout(5000, TimeUnit.MILLISECONDS)
                .build();
        Request request = new Request.Builder()
                .url(configs.getAiCallConfig().getCallbackMessageCoreUrl())
                .post(RequestBody.create(MediaType.parse("application/json;charset=utf-8"), JSON.toJSONString(callbackMessageCoreReq)))
                .build();
        Response response = okHttpClient.newCall(request).execute();
        log.info("回调通知中心response,{}", JSON.toJSONString(response));

        if (response.isSuccessful() && Objects.nonNull(response.body())) {
            String responseBody = response.body().string();
            log.info("回调通知中心response body:{}", responseBody);
            JSONObject jsonObject = JSONObject.parseObject(responseBody);
            invokeStatus = jsonObject != null && "200".equals(jsonObject.getString("code"));
        }
        return invokeStatus;
    }


    /**
     * 构建消息核心状态
     * 根据传入的状态详情和回答状态，决定返回的状态码
     * 此方法主要用于根据当前消息的核心状态，转换为系统内部使用的状态码
     *
     * @param statusDetail 状态详情，用于判断当前消息的状态
     * @param answerStatus 回答状态，用于细化消息的状态判断
     * @return 返回一个状态码，"3"表示特定的正常状态，"4"表示其他状态
     */
    public String buildMessageCoreStatus(String statusDetail, Integer answerStatus) {
        StatusDetail detail = EnumUtils.getEnum(StatusDetail.class, statusDetail);
        if (detail.getCode() == 3 && answerStatus == 0) {
            return "3";
        }
        return "4";
    }

    /**
     * 构建电销通话详情的JSON字符串
     *
     * @param callChatLogList 通话日志列表，包含多次通话的聊天记录
     * @return 返回包含各次通话详情的JSON字符串，如果输入列表为空则返回null
     */
    public String buildCallDetail(List<ChatLog> callChatLogList) {
        if (CollectionUtils.isEmpty(callChatLogList)) {
            return null;
        }
        log.info("电销文本回调callChatLogList:{}", JSON.toJSONString(callChatLogList));
        // 分组
        List<List<ChatLog>> lists = Lists.partition(callChatLogList, 2);
        List<CallDetail> callDetails = new ArrayList<>();
        // 并行处理
        lists.forEach(itemList -> {
            CallDetail callDetail = new CallDetail();
            itemList.forEach(item -> {
                if (item.getRole().equals("R")) {
                    callDetail.setAi(item.getContent());
                } else {
                    callDetail.setCust(item.getContent());
                }
            });
            callDetails.add(callDetail);
        });
        return JSON.toJSONString(callDetails);
    }

    /**
     * 根据提供的状态详情和应答状态构建消息核心断连描述
     * 主要用于客户服务中心的呼叫状态描述生成，根据不同的情景返回不同的断连原因代码或文本
     *
     * @param statusDetail 状态详情，用于确定呼叫的状态
     * @param answerStatus 应答状态，呼叫的具体结束状态代码
     * @return 返回一个字符串，表示断连的原因代码或文本如果无法匹配则返回"未知"
     */
    public String buildMessageCoreDisconnDesc(String statusDetail, Integer answerStatus) {
        StatusDetail detail = EnumUtils.getEnum(StatusDetail.class, statusDetail);
        if (detail.getCode() == 3 && disconnDesc7.contains(answerStatus)) {
            return "7";
        }
        if (detail.getCode() == 3 && answerStatus == 2) {
            return "1";
        }
        if (detail.getCode() == 3 && answerStatus == 3) {
            return "4";
        }
        if (detail.getCode() == 3 && answerStatus == 13) {
            return "无法接通";
        }
        if (detail.getCode() == 3 && disconnDesc3.contains(answerStatus)) {
            return "3";
        }
        if (detail.getCode() == 3 && disconnDesc14.contains(answerStatus)) {
            return "14";
        }
        if (detail.getCode() == 3 && disconnDesc5.contains(answerStatus)) {
            return "5";
        }
        if (detail.getCode() == 3 && (answerStatus == 6 || answerStatus == 9)) {
            return "6";
        }
        if (detail.getCode() == 3 && (answerStatus == 7 || answerStatus == 18)) {
            return "17";
        }
        if (detail.getCode() == 4) {
            return "12";
        }
        if (detail.getCode() == 15 || detail.getCode() == 16) {
            return "18";
        }
        if (detail.getCode() == 9) {
            return "9";
        }
        return "未知";
    }

    /**
     * 取消
     *
     * @param aiCallCancelRequest 请求参数
     * @return 取消状态
     */
    public ResultDto cancel(AiCallCancelRequest aiCallCancelRequest) {
        ResultDto resultDto = new ResultDto();
        List<DxAiCallRecord> aiCallRecordList = dxAiCallRecordRepository.queryProcessingRecords(aiCallCancelRequest.getUid());
        if (CollectionUtil.isEmpty(aiCallRecordList)) {
            return resultDto;
        }
        AiCallStopStatus status = AiCallStopStatus.CANCELING;
        aiCallRecordList.forEach(item -> {
            AiCallStopRecord aiCallStopRecord = AiCallStopRecord.builder()
                    .status(status.toString())
                    .bizSerial(item.getBizSerial())
                    .cancelBizSerial(aiCallCancelRequest.getActionSerial())//外呼取消流水号
                    .uid(aiCallCancelRequest.getUid())
                    .tenant(AiCallTenantEnum.DX.name())
                    .build();
            AiCallTemplate aiCallTemplate = aiCallTemplateBORepository.queryTemplateByCode(item.getTemplateCode(), null);
            aiCallStopRecordMapper.save(aiCallStopRecord);
            CancelRequest cancelRequest = CancelRequest.builder()
                    .bizSerial(item.getBizSerial())
                    .templateCode(aiCallTemplate.getChannelTemplateCode())
                    .channelAccount(aiCallTemplate.getChannelAccount()).build();
            List<CancelRequest> cancelRequestList = Arrays.asList(cancelRequest);
            try {
                Date date = new Date();
                aiCallStopRecord.setUpdatedAt(date);
                AiCallCancelResp aiCallCancelResp = jieTongSupplierClient.cancel(cancelRequestList, AiCallTenantEnum.DX.name());
                if (aiCallCancelResp.getCode() == 200 && CollectionUtil.isNotEmpty(aiCallCancelResp.getData())) {
                    if (aiCallCancelResp.getData().get(0).getStatus().equals(AiCallStopStatus.FAIL.name())) {
                        aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                    } else {
                        item.setExecStatus(ExecStatus.SUCCESS.name());
                        item.setCallStatus(CallStatus.CANCEL.name());
                        item.setStatusDetail(StatusDetail.CANCEL.name());
                        item.setUpdatedAt(date);
                        dxAiCallRecordRepository.updateByPrimaryKey(item);
                        aiCallStopRecord.setStatus(AiCallStopStatus.SUCCESS.toString());
                    }
                } else {
                    aiCallStopRecord.setStatus(AiCallStopStatus.FAIL.name());
                }
                aiCallStopRecordMapper.updateByPrimaryKey(aiCallStopRecord);

            } catch (Exception exception) {
                log.error("AI外呼，调用网关取消外呼记录异常 bizserial:{}", item.getBizSerial());
            }
        });
        return resultDto;
    }

    /**
     * 获取并转换聊天记录
     *
     * @param callSerial 通话唯一流水号
     * @return 聊天记录
     */
    public List<ChatLog> getChatLogs(String callSerial) {
        List<ChatLog> chatLogs = new ArrayList<>();
        if (StringUtils.isBlank(callSerial)) {
            return chatLogs;
        }
        List<DxAiCallChatLog> dxAiCallChatLogs = dxAiCallChatLogRepository.getByCallSerial(callSerial);
        return dxAiCallChatLogs.stream().map(item -> dxAiCallChatLogStructMapper.mapToChatLog(item)).collect(Collectors.toList());
    }
}
